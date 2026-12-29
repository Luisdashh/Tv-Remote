package com.tvbox.remote

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.Executors

data class TvDevice(
    val name: String,
    val host: String,
    val port: Int = 6466
)

class DeviceManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("tv_remote_devices", Context.MODE_PRIVATE)
    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()

    private val discovered = LinkedHashMap<String, TvDevice>()
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private var isScanning = false

    var activeDevice: TvDevice? = null
        private set

    var onConnectionChanged: ((Boolean, TvDevice?) -> Unit)? = null

    fun getSavedDevices(): List<TvDevice> {
        val raw = prefs.getString("saved_list", "[]") ?: "[]"
        val list = ArrayList<TvDevice>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    TvDevice(
                        name = obj.getString("name"),
                        host = obj.getString("host"),
                        port = obj.optInt("port", 6466)
                    )
                )
            }
        } catch (_: Exception) {
        }
        return list
    }

    fun saveDevice(device: TvDevice) {
        val current = getSavedDevices().toMutableList()
        current.removeAll { it.host == device.host && it.port == device.port }
        current.add(0, device)

        val arr = JSONArray()
        current.take(10).forEach {
            val obj = JSONObject()
            obj.put("name", it.name)
            obj.put("host", it.host)
            obj.put("port", it.port)
            arr.put(obj)
        }
        prefs.edit().putString("saved_list", arr.toString()).apply()
    }

    fun startDiscovery(onListUpdated: (List<TvDevice>) -> Unit) {
        stopDiscovery()
        discovered.clear()

        // Cargar primero los guardados para que la lista no se vea vacía
        getSavedDevices().forEach { discovered["${it.host}:${it.port}"] = it }
        mainHandler.post { onListUpdated(discovered.values.toList()) }

        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {
                isScanning = true
            }

            override fun onServiceFound(service: NsdServiceInfo) {
                if (service.serviceType.contains("androidtvremote") ||
                    service.serviceType.contains("googlecast")
                ) {
                    try {
                        nsdManager.resolveService(service, object : NsdManager.ResolveListener {
                            override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) {}
                            override fun onServiceResolved(info: NsdServiceInfo) {
                                val hostAddr = info.host?.hostAddress ?: return
                                val dev = TvDevice(
                                    name = info.serviceName ?: "Android TV",
                                    host = hostAddr,
                                    port = if (info.port > 0) info.port else 6466
                                )
                                discovered["${dev.host}:${dev.port}"] = dev
                                mainHandler.post { onListUpdated(discovered.values.toList()) }
                            }
                        })
                    } catch (_: Exception) {
                    }
                }
            }

            override fun onServiceLost(service: NsdServiceInfo) {}
            override fun onDiscoveryStopped(serviceType: String) {
                isScanning = false
            }

            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                isScanning = false
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                isScanning = false
            }
        }

        discoveryListener = listener
        try {
            nsdManager.discoverServices(
                "_androidtvremote2._tcp.",
                NsdManager.PROTOCOL_DNS_SD,
                listener
            )
        } catch (_: Exception) {
        }
    }

    fun stopDiscovery() {
        val listener = discoveryListener ?: return
        if (isScanning) {
            try {
                nsdManager.stopServiceDiscovery(listener)
            } catch (_: Exception) {
            }
        }
        discoveryListener = null
        isScanning = false
    }

    fun connect(device: TvDevice, onResult: (Boolean, String) -> Unit) {
        saveDevice(device)
        executor.execute {
            try {
                // Verifica que el dispositivo responde en la red en ese puerto
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(device.host, device.port), 2500)
                }
                activeDevice = device
                mainHandler.post {
                    onConnectionChanged?.invoke(true, device)
                    onResult(true, "Conectado a ${device.name}")
                }
            } catch (e: Exception) {
                activeDevice = null
                mainHandler.post {
                    onConnectionChanged?.invoke(false, null)
                    onResult(false, "No responde ${device.host}:${device.port}")
                }
            }
        }
    }

    fun disconnect() {
        activeDevice = null
        onConnectionChanged?.invoke(false, null)
    }

    fun sendCommand(command: String, payload: String = "") {
        val device = activeDevice ?: return
        executor.execute {
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(device.host, device.port), 1200)
                    val out = socket.getOutputStream()
                    val msg = if (payload.isEmpty()) "$command\n" else "$command:$payload\n"
                    out.write(msg.toByteArray(Charsets.UTF_8))
                    out.flush()
                }
            } catch (_: Exception) {
            }
        }
    }
}
