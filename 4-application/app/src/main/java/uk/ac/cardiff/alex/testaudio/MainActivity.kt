package uk.ac.cardiff.alex.testaudio

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.material3.Icon
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import uk.ac.cardiff.alex.testaudio.ui.theme.TestAudioTheme

enum class NavPage(val pageName: String, val icon: @Composable () -> Unit){
    TUNER_PAGE("tuner", { Icon(imageVector = Icons.Outlined.Mic, contentDescription = "tuner", tint = MaterialTheme.colorScheme.onSurfaceVariant) }),
    SCORE_PAGE("scores", { Icon(imageVector = Icons.Outlined.Assessment, contentDescription = "scores", tint = MaterialTheme.colorScheme.onSurfaceVariant) }),
    ROUTINES_PAGE("routines", { Icon(imageVector = Icons.Outlined.Checklist, contentDescription = "routines", tint = MaterialTheme.colorScheme.onSurfaceVariant) }),
    ROUTINE_PAGE("routine", {  }),
    PRACTICE_PAGE("practice", {  }),
    RESULTS_PAGE("summary", {  })
}

class MainActivity() : ComponentActivity() {
    private lateinit var recorderService: RecorderService
    private lateinit var routineViewModel: RoutineViewModel

    private lateinit var scoreDatabaseModel: ScoreDatabaseViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val frequencyViewModel = ViewModelProvider(this,
            FrequenciesViewModelFactory()
        )[FrequenciesViewModel::class.java]
        recorderService = RecorderService(frequencyViewModel, {hasAudioPermissions()}, {requestAudioPermissions()})

        val dataSource: RoutineAssetDataSource = RoutineAssetDataSource(applicationContext)
        val repository: RoutineRepository = RoutineRepository(dataSource)
        routineViewModel = ViewModelProvider(this,
            RoutineViewModel.Factory(repository)
        )[RoutineViewModel::class.java]

        val scoreDatabase = Room.databaseBuilder(applicationContext, ScoreDatabase::class.java, "score_database").build()
        this.scoreDatabaseModel = ViewModelProvider(this,
            ScoreDatabaseViewModel.Factory(ScoreRepository(scoreDatabase.scoreDao()))
        )[ScoreDatabaseViewModel::class.java]

        setContent {
            TestAudioTheme{
                AppScaffold(rememberNavController(), recorderService, routineViewModel, scoreDatabaseModel, this::onPageChanged)
            }
        }
    }

    fun onPageChanged(route: String?){
        if(route == null){
            return
        }
        Log.d("route", route)
        if(route.startsWith(NavPage.TUNER_PAGE.pageName)){
            onStartTunerScreen(route)
        }
        if(route.startsWith(NavPage.ROUTINES_PAGE.pageName)){
            onStartRoutinesScreen(route)
        }
        if(route.startsWith(NavPage.SCORE_PAGE.pageName)){
            onStartScoresScreen(route)
        }
        if(route.startsWith(NavPage.ROUTINE_PAGE.pageName)){
            onStartRoutineScreen(route)
        }
        if(route.startsWith(NavPage.PRACTICE_PAGE.pageName)){
            onStartPracticeScreen(route)
        }
    }
    fun onStartTunerScreen(route: String){
        recorderService.activate()
    }
    fun onStartRoutinesScreen(route: String){
        recorderService.deactivate()
    }
    fun onStartScoresScreen(route: String){
        recorderService.deactivate()
    }
    fun onStartRoutineScreen(route: String){
        recorderService.deactivate()
    }
    fun onStartPracticeScreen(route: String){
        recorderService.activate()
    }

    fun hasAudioPermissions(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }

    private val PERMISSION_CODE = 500
    fun requestAudioPermissions(){
        Log.d(null, "permissions status: " + ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO))

        val permissions = arrayOf(
            Manifest.permission.RECORD_AUDIO
        )

        // Filter out the permissions that are not yet granted
        val permissionsToRequest = permissions.filter { permission ->
            ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED) {
            Log.d(null, "Permissions already granted")
        } else {
            requestPermissions(permissionsToRequest, PERMISSION_CODE)
        }
    }

    override fun onStart() {
        super.onStart()

        recorderService.activate()

        if(!hasAudioPermissions()){
            requestAudioPermissions()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String?>,
        grantResults: IntArray,
        deviceId: Int
    ) {
        if(requestCode == PERMISSION_CODE){
            val resultIndex =  permissions.indexOf(Manifest.permission.RECORD_AUDIO)
            val permissionResult = grantResults[resultIndex]
            if (permissionResult == PackageManager.PERMISSION_GRANTED){
                if(hasAudioPermissions())
                    recorderService.awake()
            }
        }
    }


    override fun onPause() {
        super.onPause()
        recorderService.suspend()
    }

    override fun onStop() {
        super.onStop()
        recorderService.deactivate()
    }

    override fun onResume() {
        super.onResume()
        recorderService.awake()
    }

    override fun shouldShowRequestPermissionRationale(permission: String): Boolean {
        return true
    }
}