const routes = []
let notFoundRouteHandler = () => { throw "Route handler for unknown routes not defined" }

function addRouteHandler(pathTemplate, handler){
    //console.log("entrou no addRouteHandler ", pathTemplate)
    routes.push({pathTemplate, handler})
}
function addDefaultNotFoundRouteHandler(notFoundRH) {
    notFoundRouteHandler = notFoundRH
}

function getRouteHandler(path) {
    const [baseRoute] = path.split('?');
    const params = new URLSearchParams(path.split('?')[1])
    let id ={}
    const route = routes.find(r => {
        const pathParts = baseRoute.split('/')
        const routeParts = r.pathTemplate.split('/')
        if (pathParts.length !== routeParts.length) return false
        for (let i = 0; i < pathParts.length; i++) {
            if (pathParts[i] !== routeParts[i] && !routeParts[i].startsWith(':')) return false
            if(routeParts[i].startsWith(':')){
                let idName=routeParts[i].split(':')[1]
                id[idName]=pathParts[i]
            }
        }
        return true
    })
    return route ? {handler:route.handler,id,params}: {handler: notFoundRouteHandler, id,params}
}

const router = {
    addRouteHandler,
    getRouteHandler,
    addDefaultNotFoundRouteHandler
}

export default router