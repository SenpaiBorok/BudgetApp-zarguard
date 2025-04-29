package vcmsa.projects.zarguard

import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import android.util.Log

class MainActivity : AppCompatActivity() {
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var auth: FirebaseAuth
    private var authStateListener: FirebaseAuth.AuthStateListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        bottomNav = findViewById(R.id.bottomNavigationView)

        authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val currentUser: FirebaseUser? = firebaseAuth.currentUser
            if (currentUser != null) {
                Log.d("MainActivity", "AuthState: User is signed in (UID: ${currentUser.uid})")
                // SplashFragment handles this
            } else {
                Log.d("MainActivity", "AuthState: User is signed out")
                // SplashFragment handles this
            }
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> loadFragment(DashboardFragment())
                R.id.navigation_add_expense -> loadFragment(AddExpenseFragment())
                R.id.navigation_more -> {
                    showMorePopup()
                    return@setOnItemSelectedListener false
                }
            }
            true
        }

        supportFragmentManager.addOnBackStackChangedListener {
            val currentFragment = supportFragmentManager.findFragmentById(R.id.frameLayout)
            if (currentFragment != null) {
                setBottomNavVisibility(currentFragment)
            }
        }

        if (savedInstanceState == null) {
            //  Always show splash first — it will decide where to go next
            loadFragment(SplashFragment())
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("MainActivity", "onStart() called")
        auth.addAuthStateListener(authStateListener!!)
    }

    override fun onStop() {
        super.onStop()
        Log.d("MainActivity", "onStop() called")
        if (authStateListener != null) {
            auth.removeAuthStateListener(authStateListener!!)
        }
    }

    fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.frameLayout, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun setBottomNavVisibility(fragment: Fragment) {
        when (fragment) {
            is SplashFragment, is LoginFragment, is SignUpFragment -> {
                bottomNav.visibility = View.GONE
            }
            else -> {
                bottomNav.visibility = View.VISIBLE
            }
        }
    }

    private fun showMorePopup() {
        val popup = PopupMenu(this, bottomNav)
        popup.menuInflater.inflate(R.menu.more_menu, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_settings -> {
                    loadFragment(DashboardFragment())
                    true
                }
                R.id.menu_logout -> {
                    auth.signOut()
                    loadFragment(SplashFragment())
                    true
                }
                else -> false
            }
        }

        popup.show()
    }
}
