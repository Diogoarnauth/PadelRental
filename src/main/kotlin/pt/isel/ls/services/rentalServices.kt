class RentalService(private val rentalDataMem: RentalDataMem){
    fun getRental(rentalId: Int): RENTAL?{
        return rentalDataMem.getRental(rentalId)
    }
}

