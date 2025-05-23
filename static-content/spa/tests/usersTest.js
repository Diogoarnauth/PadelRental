import router from "../router.js";
import handlers from "../handlers.js";

chai.should();

describe('router-', function () {
  it('deve encontrar getUser por id', function () {
    router.addRouteHandler("user/:id", handlers.user.getUser);
    const { handler, id } = router.getRouteHandler("user/123");
    handler.name.should.equal("getUser");
    id.id.should.equal("123");
  });

  it('deve encontrar getListOfRentalsByUser', function () {
    router.addRouteHandler("rental/user/:userId", handlers.rental.getListOfRentalsByUser);
    const { handler, id } = router.getRouteHandler("rental/user/789");
    handler.name.should.equal("getListOfRentalsByUser");
    id.userId.should.equal("789");
  });
});
