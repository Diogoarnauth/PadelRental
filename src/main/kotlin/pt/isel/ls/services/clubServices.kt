class ClubService(private val clubDataMem: clubDataMem){
    fun getClub(clubId: Int): CLUB?{
        return clubDataMem.getClub(clubId)
    }

    fun getClubs(): MutableList<CLUB> {
        return clubDataMem.getClubs()
    }
}
