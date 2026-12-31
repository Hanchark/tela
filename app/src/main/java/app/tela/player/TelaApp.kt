package app.tela.player

import android.app.Application

class TelaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Prefs.init(this)
        Repo.init(this)
        ImageLoader.init(this)
        Yt.init(this)
        World.init(this)
    }
}
