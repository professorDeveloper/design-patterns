package behavioral.visitor.shop

import java.util.Locale

fun Long.toSom(): String = "%,d so'm".format(Locale.US, this).replace(',', ' ')
