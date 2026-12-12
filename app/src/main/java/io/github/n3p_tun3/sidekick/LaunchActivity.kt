package io.github.n3p_tun3.sidekick

import android.app.Activity
import android.os.Bundle
import android.widget.Toast

/**
 * Invisible trampoline behind the "open safely" shortcuts:
 * turn developer options off, start the watcher, then open the target app.
 * The target app never sees developer options on.
 */
class LaunchActivity : Activity() {

    companion object {
        const val EXTRA_PACKAGE = "target_package"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pkg = intent.getStringExtra(EXTRA_PACKAGE)
        val launch = pkg?.let { packageManager.getLaunchIntentForPackage(it) }

        if (launch == null) {
            Toast.makeText(this, "That app is no longer installed", Toast.LENGTH_SHORT).show()
        } else if (!Guard.hasPermission(this)) {
            Toast.makeText(this, "Sidekick needs one more setup step. Open Sidekick to finish it.", Toast.LENGTH_LONG).show()
        } else {
            Guard.hide(this, pkg)
            WatchService.start(this, pkg)
            startActivity(launch)
        }
        finish()
    }
}
