package behavioral.state

class Human {
    private var activity: Activity = Sleeping()

    fun setActivity(activity: Activity) {
        this.activity = activity
    }

    fun changeActivity() {
        activity = when (activity) {
            is Sleeping -> Training()
            is Training -> Reading()
            else -> Sleeping()
        }
    }

    fun justDoIt() {
        activity.justDoIt()
    }
}
