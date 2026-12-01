package com.example.localizacin

import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

class Ejercicio3Activity : AppCompatActivity() {

    private lateinit var btnSimularRuta: Button
    private lateinit var recyclerViewRecorrido: RecyclerView
    private val listaPuntos = mutableListOf<String>()
    private lateinit var adapter: RecorridoAdapter

    private val handler = Handler(Looper.getMainLooper())
    private var indiceSimulacion = 0
    private var simulando = false

    // Ruta simulada estilo GPX (ej. alrededor de una zona)
    private val rutaGpxSimulada = listOf(
        Pair(4.6097, -74.0817), // Bogotá centro inicial
        Pair(4.6100, -74.0820),
        Pair(4.6105, -74.0825),
        Pair(4.6110, -74.0830),
        Pair(4.6115, -74.0835),
        Pair(4.6120, -74.0840),
        Pair(4.6125, -74.0845),
        Pair(4.6130, -74.0850)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ejercicio3)

        btnSimularRuta = findViewById(R.id.btnSimularRuta)
        recyclerViewRecorrido = findViewById(R.id.recyclerViewRecorrido)

        adapter = RecorridoAdapter(listaPuntos)
        recyclerViewRecorrido.layoutManager = LinearLayoutManager(this)
        recyclerViewRecorrido.adapter = adapter

        btnSimularRuta.setOnClickListener {
            if (!simulando) {
                iniciarSimulacion()
            } else {
                detenerSimulacion()
            }
        }
    }

    private fun iniciarSimulacion() {
        simulando = true
        btnSimularRuta.text = "Detener Simulación"
        listaPuntos.clear()
        adapter.notifyDataSetChanged()
        indiceSimulacion = 0

        handler.post(object : Runnable {
            override fun run() {
                if (!simulando) return

                if (indiceSimulacion < rutaGpxSimulada.size) {
                    val (lat, lon) = rutaGpxSimulada[indiceSimulacion]
                    val puntoStr = "Punto ${indiceSimulacion + 1} - Lat: $lat, Lon: $lon"
                    listaPuntos.add(0, puntoStr) // Agregar arriba
                    adapter.notifyItemInserted(0)
                    recyclerViewRecorrido.scrollToPosition(0)

                    indiceSimulacion++
                    handler.postDelayed(this, 2500L)
                } else {
                    detenerSimulacion()
                    Toast.makeText(this@Ejercicio3Activity, "Simulación de ruta finalizada", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun detenerSimulacion() {
        simulando = false
        handler.removeCallbacksAndMessages(null)
        btnSimularRuta.text = "Iniciar Simulación de Ruta GPX"
    }

    override fun onDestroy() {
        super.onDestroy()
        detenerSimulacion()
    }

    class RecorridoAdapter(private val items: List<String>) :
        RecyclerView.Adapter<RecorridoAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvItem: TextView = view.findViewById(android.R.id.text1)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_1, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.tvItem.text = items[position]
            holder.tvItem.textSize = 14f
        }

        override fun getItemCount() = items.size
    }
}
