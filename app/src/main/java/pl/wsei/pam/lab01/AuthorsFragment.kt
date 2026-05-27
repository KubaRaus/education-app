package pl.wsei.pam.lab01

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class AuthorsFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Ładujemy nasz nowy ładny plik XML
        return inflater.inflate(R.layout.fragment_authors, container, false)
    }
}