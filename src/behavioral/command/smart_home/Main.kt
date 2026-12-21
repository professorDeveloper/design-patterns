package behavioral.command.smart_home

import behavioral.command.smart_home.commands.AirConditionerOffCommand
import behavioral.command.smart_home.commands.AirConditionerOnCommand
import behavioral.command.smart_home.commands.LightOffCommand
import behavioral.command.smart_home.commands.LightOnCommand
import behavioral.command.smart_home.control.RemoteControl
import behavioral.command.smart_home.devices.AirConditioner
import behavioral.command.smart_home.devices.Light

fun main(args: Array<String>) {
    val remoteControl = RemoteControl()

    val light = Light()
    val airConditioner = AirConditioner()

    val lightOnCommand = LightOnCommand(light)
    val lightOffCommand = LightOffCommand(light)

    val airConditionerOnCommand = AirConditionerOnCommand(airConditioner)
    val airConditionerOffCommand = AirConditionerOffCommand(airConditioner)
    remoteControl.addCommand(lightOnCommand)
    remoteControl.addCommand(lightOffCommand)
    remoteControl.addCommand(airConditionerOnCommand)
    remoteControl.addCommand(airConditionerOffCommand)


    remoteControl.showCommands()

    remoteControl.executeCommand("Light On")

    remoteControl.executeCommand("Light Off")

    remoteControl.executeCommand("Air Conditioner On")

    remoteControl.executeCommand("Air Conditioner Off")

    remoteControl.remoteCommand("TV On")
}