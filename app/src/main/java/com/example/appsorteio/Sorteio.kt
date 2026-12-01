package com.example.appsorteio

data class Sorteio(
    var id: Long = 0,
    var titulo: String,
    var tipo: String,
    var parametros: String,
    var resultado: String,
    var data: String
)
