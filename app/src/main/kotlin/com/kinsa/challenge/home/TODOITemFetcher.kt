package com.kinsa.challenge.home

import TODOItem

interface TODOITemFetcher {
    fun fetchItems(): List<TODOItem>
}

class TODOItemFetcherImpl: TODOITemFetcher {
    override fun fetchItems(): List<TODOItem> {
        return emptyList()//TODO:
    }
}
