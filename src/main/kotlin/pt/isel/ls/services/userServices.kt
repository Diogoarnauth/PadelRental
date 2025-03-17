class UserService(private val userDataMem: userDataMem){
    fun getUser(userId: Int): USER?{
        return userDataMem.getUser(userId)
    }
}

