import router from "../router.js";
import handlers from "../handlers.js";

chai.should();

describe('router', function () {
  it('deve encontrar getClubs', function () {
    router.addRouteHandler("clubs", handlers.club.getClubs);
    const { handler } = router.getRouteHandler("clubs");
    handler.name.should.equal("getClubs");
  });

  it('deve encontrar getClub com cid', function () {
    router.addRouteHandler("club/:cid", handlers.club.getClub);
    const { handler, id } = router.getRouteHandler("club/12");
    handler.name.should.equal("getClub");
    id.cid.should.equal("12");
  });
});
