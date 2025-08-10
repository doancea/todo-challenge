package com.kinsa.challenge.todo

import TODOItem

interface TODOITemFetcher {
    fun fetchItems(): List<TODOItem>
}

class TODOItemFetcherImpl: TODOITemFetcher {
    override fun fetchItems(): List<TODOItem> {
        return emptyList()
    }
}
