package behavioral.command.smart_home.commands

import behavioral.command.smart_home.commands.base.Command
import behavioral.command.smart_home.devices.Light

class LightOnCommand(private val light: Light) : Command {
    override val name: String = "Light On"

    override fun execute() {
        light.turnOn()
    }
}