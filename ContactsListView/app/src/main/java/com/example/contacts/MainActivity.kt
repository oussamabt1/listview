package com.example.contacts

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // 1) Les données : une liste MODIFIABLE (mutableListOf) de chaînes simples
    private val contacts = mutableListOf(
        "Ahmed Ben Ali",
        "Sarra Trabelsi",
        "Mohamed Gharbi",
        "Ines Jaziri",
        "Youssef Mansouri",
        "Amira Chaabane",
        "Karim Bouazizi",
        "Nour Hammami"
    )

    // 2) L'adaptateur fait le lien entre les données et la ListView
    private lateinit var adapter: ArrayAdapter<String>

    // 3) Les vues
    private lateinit var etContact: EditText
    private lateinit var btnModifier: Button
    private lateinit var btnAjouter: Button
    private lateinit var lvContacts: ListView

    // Position de l'élément sélectionné (-1 = aucune sélection)
    private var positionSelectionnee = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Réflexion : après une rotation, l'activité est recréée -> on restaure la liste
        savedInstanceState?.getStringArrayList(KEY_CONTACTS)?.let {
            contacts.clear()
            contacts.addAll(it)
        }
        positionSelectionnee = savedInstanceState?.getInt(KEY_POSITION, -1) ?: -1

        // Récupération des vues déclarées dans activity_main.xml
        etContact = findViewById(R.id.etContact)
        btnModifier = findViewById(R.id.btnModifier)
        btnAjouter = findViewById(R.id.btnAjouter)
        lvContacts = findViewById(R.id.lvContacts)

        // Création de l'adaptateur avec un layout Android prédéfini
        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_activated_1,
            contacts
        )
        lvContacts.adapter = adapter

        if (positionSelectionnee in contacts.indices) {
            lvContacts.setItemChecked(positionSelectionnee, true)
        } else {
            positionSelectionnee = -1
        }

        // Clic sur un élément de la liste -> on copie son texte dans l'EditText
        lvContacts.setOnItemClickListener { _, _, position, _ ->
            positionSelectionnee = position
            lvContacts.setItemChecked(position, true)
            etContact.setText(contacts[position])
            etContact.setSelection(etContact.text.length) // curseur à la fin
            etContact.requestFocus()
        }

        // Exercice "Supprimer" : appui long + confirmation
        lvContacts.setOnItemLongClickListener { _, _, position, _ ->
            confirmerSuppression(position)
            true
        }

        // Clic sur "Modifier"
        btnModifier.setOnClickListener { modifierContact() }

        // Exercice "Ajouter"
        btnAjouter.setOnClickListener { ajouterContact() }

        // Bonus : la touche "Terminé" du clavier valide aussi la modification
        etContact.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                modifierContact()
                true
            } else {
                false
            }
        }
    }

    private fun modifierContact() {
        // Vérification 1 : un élément doit être sélectionné
        if (positionSelectionnee == -1) {
            Toast.makeText(this, R.string.msg_aucune_selection, Toast.LENGTH_SHORT).show()
            return
        }

        // Vérification 2 : le texte ne doit pas être vide
        val nouveauNom = etContact.text.toString().trim()
        if (nouveauNom.isEmpty()) {
            etContact.error = getString(R.string.msg_nom_vide)
            return
        }

        // Exercice "Doublons" : refuser un nom déjà présent (sauf l'élément lui-même)
        if (existeDeja(nouveauNom, ignorerPosition = positionSelectionnee)) {
            etContact.error = getString(R.string.msg_doublon)
            return
        }

        // Mise à jour de la donnée...
        contacts[positionSelectionnee] = nouveauNom
        // Exercice "Tri" : ordre alphabétique après chaque modification
        contacts.sort()
        // ...puis on prévient l'adaptateur pour qu'il redessine la liste
        adapter.notifyDataSetChanged()

        // Après le tri, les positions ont changé : on re-sélectionne le contact modifié
        positionSelectionnee = contacts.indexOf(nouveauNom)
        lvContacts.setItemChecked(positionSelectionnee, true)
        lvContacts.smoothScrollToPosition(positionSelectionnee)

        Toast.makeText(this, "Contact modifié : $nouveauNom", Toast.LENGTH_SHORT).show()
    }

    private fun ajouterContact() {
        val nom = etContact.text.toString().trim()
        if (nom.isEmpty()) {
            etContact.error = getString(R.string.msg_nom_vide)
            return
        }
        if (existeDeja(nom)) {
            etContact.error = getString(R.string.msg_doublon)
            return
        }

        contacts.add(nom)
        contacts.sort()
        adapter.notifyDataSetChanged()

        positionSelectionnee = contacts.indexOf(nom)
        lvContacts.setItemChecked(positionSelectionnee, true)
        lvContacts.smoothScrollToPosition(positionSelectionnee)

        Toast.makeText(this, "Contact ajouté : $nom", Toast.LENGTH_SHORT).show()
    }

    private fun confirmerSuppression(position: Int) {
        val nom = contacts[position]
        AlertDialog.Builder(this)
            .setTitle(R.string.titre_suppression)
            .setMessage(getString(R.string.msg_suppression, nom))
            .setPositiveButton(R.string.btn_oui) { _, _ ->
                contacts.removeAt(position)
                adapter.notifyDataSetChanged()
                // Les positions ont changé : on annule la sélection
                lvContacts.clearChoices()
                positionSelectionnee = -1
                etContact.text.clear()
                Toast.makeText(this, "Contact supprimé : $nom", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.btn_non, null)
            .show()
    }

    private fun existeDeja(nom: String, ignorerPosition: Int = -1): Boolean =
        contacts.withIndex().any { (i, c) ->
            i != ignorerPosition && c.equals(nom, ignoreCase = true)
        }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(KEY_CONTACTS, ArrayList(contacts))
        outState.putInt(KEY_POSITION, positionSelectionnee)
    }

    companion object {
        private const val KEY_CONTACTS = "contacts"
        private const val KEY_POSITION = "position"
    }
}
