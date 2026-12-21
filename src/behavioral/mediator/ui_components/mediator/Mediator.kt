package behavioral.mediator.ui_components.mediator

import behavioral.mediator.ui_components.mediator.impl.Component

interface Mediator {
    fun notify(sender: Component, event: String)
}