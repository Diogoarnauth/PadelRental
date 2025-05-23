import router from "../router.js";
import handlers from "../handlers.js";

chai.should();

describe('router', function () {
  it('deve encontrar getCourts por club', function () {
    router.addRouteHandler("court/club/:cid", handlers.court.getCourts);
    const { handler, id } = router.getRouteHandler("court/club/7");
    handler.name.should.equal("getCourts");
    id.cid.should.equal("7");
  });

  it('deve encontrar getCourt por crid', function () {
    router.addRouteHandler("courts/court/:crid", handlers.court.getCourt);
    const { handler, id } = router.getRouteHandler("courts/court/5");
    handler.name.should.equal("getCourt");
    id.crid.should.equal("5");
  });

  it('deve encontrar createCourt', function () {
    router.addRouteHandler("court/club/:cid/create", handlers.court.createCourt);
    const { handler, id } = router.getRouteHandler("court/club/9/create");
    handler.name.should.equal("createCourt");
    id.cid.should.equal("9");
  });
});
