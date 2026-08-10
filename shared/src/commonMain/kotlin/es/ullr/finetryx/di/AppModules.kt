package es.ullr.finetryx.di

import org.koin.core.module.Module

val appModules: List<Module> = listOf(dataModule, domainModule, uiModule)
