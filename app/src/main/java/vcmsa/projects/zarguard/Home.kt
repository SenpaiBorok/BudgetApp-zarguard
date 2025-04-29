package vcmsa.projects.zarguard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class Home : Fragment(R.layout.fragment_home) {

    private lateinit var totalExpensesTextView: TextView
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        totalExpensesTextView = view.findViewById(R.id.totalExpensesTextView)
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        val uid = auth.currentUser?.uid ?: return

        // Example: Count number of expenses
        database.child("expenses").child(uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val total = snapshot.childrenCount
                    totalExpensesTextView.text = "You have $total recorded expense(s)"
                }

                override fun onCancelled(error: DatabaseError) {
                    totalExpensesTextView.text = "Could not load expenses"
                }
            })
    }
}
