package app.gdt.csgocaseopeningsim.utils

import java.net.URI

fun URI.addQueryParameters(vararg p: Pair<String, String>): URI {
    var query = this.query ?: ""

    for ((k, v) in p)
        query +=
            (if (query.isEmpty()) "" else "&") +
            "$k=$v"

    return URI(
        this.scheme,
        this.authority,
        this.path,
        query,
        this.fragment
    )
}
