import router from "../router.js";
import handlers from "../handlers.js";

chai.should();

describe('router', function () {
  it('deve encontrar getRentalsCourt', function () {
    router.addRouteHandler("rental/club/:cid/court/:crid", handlers.rental.getRentalsCourt);
    const { handler, id } = router.getRouteHandler("rental/club/1/court/2");
    handler.name.should.equal("getRentalsCourt");
    id.cid.should.equal("1");
    id.crid.should.equal("2");
  });

  it('deve encontrar getRental', function () {
    router.addRouteHandler("rental/:rid", handlers.rental.getRental);
    const { handler, id } = router.getRouteHandler("rental/42");
    handler.name.should.equal("getRental");
    id.rid.should.equal("42");
  });

  it('deve encontrar deleteRental', function () {
    router.addRouteHandler("rental/:rid/eraser/user/:user", handlers.rental.deleteRental);
    const { handler, id } = router.getRouteHandler("rental/12/eraser/user/5");
    handler.name.should.equal("deleteRental");
    id.rid.should.equal("12");
    id.user.should.equal("5");
  });

  it('deve encontrar updateRental', function () {
    router.addRouteHandler("rental/:rid/update", handlers.rental.updateRental);
    const { handler, id } = router.getRouteHandler("rental/88/update");
    handler.name.should.equal("updateRental");
    id.rid.should.equal("88");
  });
});
