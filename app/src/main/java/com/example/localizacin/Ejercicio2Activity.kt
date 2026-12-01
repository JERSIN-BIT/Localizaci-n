package com.example.localizacin

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class Ejercicio2Activity : AppCompatActivity(), LocationListener {

    private lateinit var tvTargetInfo: TextView
    private lateinit var tvSalida2: TextView
    private lateinit var btnSetTargetHere: Button
    private lateinit var locationManager: LocationManager

    private var targetLocation: Location? = null
    private var notificationSent = false
    private val CHANNEL_ID = "proximidad_channel"
    private val NOTIFICATION_ID = 2001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ejercicio2)

        tvTargetInfo = findViewById(R.id.tvTargetInfo)
        tvSalida2 = findViewById(R.id.tvSalida2)
        btnSetTargetHere = findViewById(R.id.btnSetTargetHere)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        createNotificationChannel()

        btnSetTargetHere.setOnClickListener {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                val proveedor = if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER))
                    LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
                val current = locationManager.getLastKnownLocation(proveedor)
                if (current != null) {
                    targetLocation = Location("target").apply {
                        latitude = current.latitude
                        longitude = current.longitude
                    }
                    notificationSent = false
                    tvTargetInfo.text = "Destino establecido en: Lat ${targetLocation!!.latitude}, Lon ${targetLocation!!.longitude}"
                    log("Nuevo punto destino fijado aquí.")
                } else {
                    Toast.makeText(this, "No hay ubicación actual disponible", Toast.LENGTH_SHORT).show()
                }
            }
        }

        iniciarMonitoreo()
    }

    private fun iniciarMonitoreo() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            log("Permisos de ubicación no concedidos.")
            return
        }

        val proveedor = when {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> {
                log("No hay proveedores habilitados.")
                return
            }
        }

        // Establecer un destino por defecto si no hay (ej. última ubicación conocida o coordenadas de prueba)
        val last = locationManager.getLastKnownLocation(proveedor)
        if (last != null && targetLocation == null) {
            // Ponemos el destino 30 metros al norte o usamos last como destino inicial si se desea
            targetLocation = Location("target").apply {
                latitude = last.latitude + 0.0004 // ~44 metros
                longitude = last.longitude
            }
            tvTargetInfo.text = "Destino predeterminado: Lat ${targetLocation!!.latitude}, Lon ${targetLocation!!.longitude}"
        }

        locationManager.requestLocationUpdates(proveedor, 3000L, 1f, this)
        log("Monitoreando proximidad al destino...")
    }

    override fun onLocationChanged(location: Location) {
        if (targetLocation == null) {
            log("Ubicación actual: Lat ${location.latitude}, Lon ${location.longitude} (Destino no fijado)")
            return
        }

        val distancia = location.distanceTo(targetLocation!!)
        log("Actual: Lat ${location.latitude}, Lon ${location.longitude}\nDistancia al destino: ${String.format("%.1f", distancia)} m")

        if (distancia < 50.0) {
            log("¡Has llegado a tu destino (< 50m)!")
            if (!notificationSent) {
                enviarNotificacionLlegada()
                notificationSent = true
            }
        } else {
            // Si el usuario se aleja más de 50 metros, permitimos volver a notificar si regresa
            if (distancia > 60.0) {
                notificationSent = false
            }
        }
    }

    private fun enviarNotificacionLlegada() {
        Toast.makeText(this, "Has llegado a tu destino", Toast.LENGTH_LONG).show()

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("Llegada a Destino")
            .setContentText("Has llegado a tu destino (< 50 metros).")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        try {
            with(NotificationManagerCompat.from(this)) {
                if (ActivityCompat.checkSelfPermission(
                        this@Ejercicio2Activity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    notify(NOTIFICATION_ID, builder.build())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Proximidad Channel"
            val descriptionText = "Canal para notificaciones de llegada a destino"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun log(texto: String) {
        tvSalida2.append("$texto\n")
    }

    override fun onPause() {
        super.onPause()
        if (::locationManager.isInitialized) {
            locationManager.removeUpdates(this)
        }
    }
}
