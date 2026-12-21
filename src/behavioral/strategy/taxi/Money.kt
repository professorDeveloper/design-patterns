package behavioral.strategy.taxi

import java.util.Locale

fun Long.toSom(): String = "%,d so'm".format(Locale.US, this).replace(',', ' ')
