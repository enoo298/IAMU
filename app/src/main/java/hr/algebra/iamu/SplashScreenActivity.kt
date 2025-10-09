package hr.algebra.iamu

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import hr.algebra.iamu.api.TvWorker
import hr.algebra.iamu.databinding.ActivitySplashScreenBinding
import hr.algebra.iamu.framework.applyAnimation
import hr.algebra.iamu.framework.callDelayed
import hr.algebra.iamu.framework.getBooleanPreference
import hr.algebra.iamu.framework.isOnline
import hr.algebra.iamu.framework.setBooleanPreference
import hr.algebra.iamu.framework.startActivity

private const val DELAY = 3000L
const val DATA_IMPORTED = "hr.algebra.iamu.data_imported"

class SplashScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startAnimations()
        redirect()
    }

    private fun startAnimations() {
        binding.tvSplash.applyAnimation(R.anim.blink)
        binding.ivSplash.applyAnimation(R.anim.rotate)
    }

    private fun redirect() {

        if (getBooleanPreference(DATA_IMPORTED)) {
            callDelayed(DELAY) { startActivity<HostActivity>(); finish() }
            return
        }


        if (!isOnline()) {
            binding.tvSplash.text = getString(R.string.no_internet)
            callDelayed(DELAY) { finish() }
            return
        }


        val request = OneTimeWorkRequestBuilder<TvWorker>()
            .setInputData(workDataOf("MAX_ITEMS" to 20))
            .build()

        val wm = WorkManager.getInstance(this)
        wm.enqueueUniqueWork(DATA_IMPORTED, ExistingWorkPolicy.REPLACE, request)

        wm.getWorkInfoByIdLiveData(request.id).observe(this) { info ->
            when (info?.state) {
                WorkInfo.State.SUCCEEDED -> {
                    setBooleanPreference(DATA_IMPORTED)
                    startActivity<HostActivity>()
                    finish()
                }
                WorkInfo.State.FAILED, WorkInfo.State.CANCELLED -> {
                    binding.tvSplash.text = getString(R.string.no_internet)
                    callDelayed(1200) { finish() }
                }
                else -> Unit
            }
        }
    }
}
