class CourtsService(private val courtsDataMem: CourtsDataMem){
    fun getCourt(crid: Int): COURT?{
        return courtsDataMem.getInfoOfACourt(crid)
    }
}
