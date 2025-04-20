function createElement(name, attributes, ...children) {
    let element = document.createElement(name);
    if (attributes !== null && typeof attributes === 'object') {
        for (let key in attributes) {
            if (key === 'className') {
                element.className = attributes[key];
            } else if (key === 'style') {
                element.style.cssText = attributes[key];
            } else if (key === 'list') {
                element.setAttribute('list', attributes[key]);
            } else if (key in element) {
                element[key] = attributes[key];
            } else {
                element.setAttribute(key, attributes[key]);
            }
        }
    }
    for (let child of children) {
        if (typeof child === 'string') {
            child = document.createTextNode(child);
        }
        if (child !== null && child.nodeType !== undefined) {
            element.appendChild(child);
        }
    }
    return element;
}

export function br() {
    return document.createElement("br")
}

export function div(attributes, ...children) {
    return createElement("div", attributes, ...children)
}

export function span(attributes, ...children) {
    return createElement("span", attributes, ...children)

}

export function dropdown(attributes, ...children) {
    return createElement("dropdown", attributes, ...children)
}

export function a(attributes, ...children) {
    return createElement("a", attributes, ...children);
}

export function select(attributes, ...children) {
    return createElement("select", attributes, ...children)
}

export function option(attributes, text, ...children) {
    let optionElement = createElement("option", attributes, ...children)
    optionElement.innerText = text
    return optionElement
}

export function footer(attributes, ...children) {
    return createElement("footer", attributes, ...children)
}

export function input(attributes, ...children) {
    return createElement("input", attributes, ...children)
}

export function h1(attributes, text, ...children) {
    let h1Element = createElement("h1", attributes, ...children)
    h1Element.innerText = text
    return h1Element
}

export function h2(attributes, text, ...children) {
    let h2Element = createElement("h2", attributes, ...children)
    h2Element.innerText = text
    return h2Element
}

export function button(attributes, text, ...children) {
    let buttonElement = createElement("button", attributes, ...children)
    buttonElement.innerText = text
    return buttonElement
}

export function h5(attributes, text, ...children) {
    let h5Element = createElement("h5", attributes, ...children)
    h5Element.innerText = text
    return h5Element
}

export function createNavBar(hrefs, navBar, loggedIn=true) {
    let divElem = div({className: 'container-fluid'});
    let aTitle = h1({className: 'navbar-brand'}, 'LS - G06 Padel Management Application')
    divElem.appendChild(aTitle)
    for (let href of hrefs) {
        if (href instanceof HTMLElement) {
            divElem.appendChild(href);
        } else {
            let aElement = a({href: href.href, className: href.className}, href.text)
            if (href.onclick) {
                aElement.onclick = href.onclick;
            }
            divElem.appendChild(aElement)
        }
    }

    console.log("navBar", navBar)
    navBar.replaceChildren(divElem)
}