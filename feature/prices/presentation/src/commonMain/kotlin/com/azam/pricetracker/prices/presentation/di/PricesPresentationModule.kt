package com.azam.pricetracker.prices.presentation.di

import com.azam.pricetracker.prices.presentation.details.DetailsViewModel
import com.azam.pricetracker.prices.presentation.feed.FeedViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val pricesPresentationModule = module {
    viewModelOf(::FeedViewModel)
    viewModelOf(::DetailsViewModel)
}
