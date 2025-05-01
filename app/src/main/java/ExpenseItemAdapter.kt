package vcmsa.projects.zarguard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

data class ExpenseItem(
    val merchant: String,
    val amount: Double,
    val date: String,
    val imageUrl: String? = null
)

class ExpenseItemAdapter(private val items: List<ExpenseItem>) :
    RecyclerView.Adapter<ExpenseItemAdapter.ExpenseViewHolder>() {

    inner class ExpenseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val merchantText: TextView = view.findViewById(R.id.merchantText)
        val amountText: TextView = view.findViewById(R.id.amountText)
        val dateText: TextView = view.findViewById(R.id.dateText)
        val receiptImage: ImageView = view.findViewById(R.id.receiptImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val item = items[position]
        holder.merchantText.text = item.merchant
        holder.amountText.text = "Amount: R%.2f".format(item.amount)
        holder.dateText.text = item.date

        if (!item.imageUrl.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(item.imageUrl)
                .into(holder.receiptImage)
        } else {
            holder.receiptImage.setImageResource(R.drawable.placeholder)
        }
    }

    override fun getItemCount() = items.size
}
