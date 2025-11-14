package org.vrs.telephone

import org.springframework.boot.Banner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.builder.SpringApplicationBuilder

@SpringBootApplication
class TelephoneApplication

fun main(args: Array<String>) {
	SpringApplicationBuilder(TelephoneApplication::class.java)
		.bannerMode(Banner.Mode.OFF)
		.run(*args)
}
