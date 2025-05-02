package vcmsa.projects.zarguard

import ExpenseItem
import android.app.AlertDialog
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class ExpenseItemAdapter(private val expenseList: List<ExpenseItem>) :
    RecyclerView.Adapter<ExpenseItemAdapter.ExpenseViewHolder>() {

    inner class ExpenseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val merchantText: TextView = view.findViewById(R.id.merchantTextView)
        val amountText: TextView = view.findViewById(R.id.amountTextView)
        val dateText: TextView = view.findViewById(R.id.dateTextView)
        val receiptImage: ImageView = view.findViewById(R.id.receiptImageView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val item = expenseList[position]
        holder.merchantText.text = item.merchant
        holder.amountText.text = "R%.2f".format(item.amount)
        holder.dateText.text = item.date

        if (!item.localImagePath.isNullOrEmpty()) {
            val bitmap = BitmapFactory.decodeFile(item.localImagePath)
            holder.receiptImage.setImageBitmap(bitmap)
            holder.receiptImage.visibility = View.VISIBLE

            // 👇 Handle click to enlarge
            holder.receiptImage.setOnClickListener {
                showImagePopup(holder.itemView, item.localImagePath!!)
            }
        } else {
            holder.receiptImage.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = expenseList.size

    // Popup to enlarge image
    private fun showImagePopup(view: View, imagePath: String) {
        val context = view.context
        val imageView = ImageView(context).apply {
            val bitmap = BitmapFactory.decodeFile(imagePath)
            setImageBitmap(bitmap)
            adjustViewBounds = true
            setPadding(24, 24, 24, 24)
        }

        AlertDialog.Builder(context)
            .setView(imageView)
            .setPositiveButton("Close") { dialog, _ -> dialog.dismiss() }
            .create()
            .show()
    }
}
