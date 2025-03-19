class ClubService(private val clubDataMem: clubDataMem, private val usersDataMem: userDataMem){
    fun getClub(clubId: Int?): Any?{
        if (clubId == null) throw MissingParameterException("Missing or invalid club ID")
        val club = clubDataMem.getClub(clubId)
        if (club == null) throw NotFoundException("Club Not Found")
        return club
    }

    fun getClubs():Any{
        val clubs =  clubDataMem.getAllClubs()

        if (clubs == null) throw NotFoundException("There are no clubs in memory")

        return clubs
    }

    fun newClub (name:String, owner:Int):Any{
       if (name.trim().isEmpty()) throw MissingParameterException("Missing club name") //mudei para esta exceção

        usersDataMem.getUser(owner) ?: throw  InvalidParameterException("Invalid user")//blblblb

        return clubDataMem.newClub(name, owner) //sqe .toString()
    }
}

