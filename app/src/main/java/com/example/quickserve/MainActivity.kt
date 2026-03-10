package com.example.quickserve

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.yourname.quickserve.Service

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var serviceAdapter: ServiceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Fix status bar overlap issue
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.statusBarColor = ContextCompat.getColor(this, R.color.primary)
        }

        // Handle display cutout for devices with notch
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }

        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        val services = getDummyServices()
        serviceAdapter = ServiceAdapter(services) { service ->
            val intent = Intent(this, OrderActivity::class.java)
            intent.putExtra("service_name", service.name)
            intent.putExtra("service_price", service.price)
            intent.putExtra("service_duration", service.duration)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = serviceAdapter
    }

    private fun getDummyServices(): List<Service> {
        return listOf(
            Service("Home Cleaning", "Complete house cleaning service", "₹499", "2-3 hours", R.drawable.ic_home_repair_service),
            Service("Plumbing", "Fix leaks, install fixtures", "₹299", "1-2 hours", R.drawable.ic_plumbing),
            Service("Electrical Work", "Wiring, fan installation", "₹399", "1-2 hours", R.drawable.ic_electrical_services),
            Service("AC Repair", "AC servicing and repair", "₹599", "2-4 hours", R.drawable.ic_ac_unit),
            Service("Gardening", "Plant care, lawn maintenance", "₹249", "1-2 hours", R.drawable.ic_local_florist),
            Service("Painting", "Wall painting service", "₹799", "4-6 hours", R.drawable.ic_format_paint)
        )
    }
}


class ServiceAdapter(
    private val services: List<Service>,
    private val onServiceClick: (Service) -> Unit
) : RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder>() {

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ServiceViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_service, parent, false)
        return ServiceViewHolder(view)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        holder.bind(services[position])
    }

    override fun getItemCount() = services.size

    inner class ServiceViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val ivServiceIcon: ImageView = itemView.findViewById(R.id.ivServiceIcon)
        private val tvServiceName: TextView = itemView.findViewById(R.id.tvServiceName)
        private val tvServiceDescription: TextView = itemView.findViewById(R.id.tvServiceDescription)
        private val tvServicePrice: TextView = itemView.findViewById(R.id.tvServicePrice)
        private val btnBookService: Button = itemView.findViewById(R.id.btnBookService)

        fun bind(service: Service) {
            ivServiceIcon.setImageResource(service.iconRes)
            tvServiceName.text = service.name
            tvServiceDescription.text = service.description
            tvServicePrice.text = service.price

            btnBookService.setOnClickListener {
                onServiceClick(service)
            }
        }
    }
}
