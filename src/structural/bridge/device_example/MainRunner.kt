package structural.bridge.device_example

import structural.bridge.device_example.adaptor.XiaomiDeviceAdaptor
import structural.bridge.device_example.base.BasicRemote
import structural.bridge.device_example.devices.Radio
import structural.bridge.device_example.devices.Tv
import structural.bridge.device_example.devices.XiaomiDevice

fun main(args: Array<String>) {
    val remotes = listOf(
        BasicRemote(Radio()),
        BasicRemote(Tv()),
        BasicRemote(XiaomiDeviceAdaptor(XiaomiDevice()))
    )

    remotes.forEach { remote ->
        remote.turnOn()
        remote.setVolume(10)
    }
}
