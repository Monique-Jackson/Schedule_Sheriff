package com.example.schedule_sheriff.ui.TrophyPath

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.view.MenuItem
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.schedule_sheriff.FirebaseHelper
import com.example.schedule_sheriff.R
import java.io.Console

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"
private lateinit var TrophyBar: ImageView


/**
 * A simple [Fragment] subclass.
 * Use the [TrophyPathFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class TrophyPathFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)

        }
    }

    /// Calculates the trophy bar value
    fun CalculateTrophyPath() {
        val maxMargin = 2000
        var trophyBarValue:Int =0

        FirebaseHelper.getTotalTrophies {totalTrophies ->
            //If trophies are greater than max on trophy bar the bar will be set to max
            if (totalTrophies > 2001) {
                trophyBarValue = 0
            }
            //If trophies are less than or = to 0 then trophy bar will be set to min value
            else if(totalTrophies <= 0){
                trophyBarValue = 1940
            }
            //If in between the value will be calculated
            else {
                val percentage = (totalTrophies.toDouble() / 2001) * 100
                if(percentage < 0)
                {
                    trophyBarValue=
                        (maxMargin * (1 - percentage / 100)).toInt() // Calculate top margin based on percentage of trophies
                }
                else if (percentage.toInt() <= 0){
                    trophyBarValue = 740
                }

            }
            //Displays the data in the view by changing the marginTop
            val layoutParams = TrophyBar.layoutParams as ViewGroup.MarginLayoutParams
            layoutParams.topMargin = trophyBarValue // Set top margin
            TrophyBar.layoutParams = layoutParams // Apply the layout params
        }


    }

    ///Checks players trophy progress
    fun CheckRank()
    {
        FirebaseHelper.getTotalTrophies {totalTrophies ->
           if(totalTrophies<=500)
           {
               Toast.makeText(requireContext(),"You are currently an outlaw!",Toast.LENGTH_LONG).show()
           }
            else if(totalTrophies in 501..1000)
           {
               Toast.makeText(requireContext(),"Congratulations you are a CITIZEN!",Toast.LENGTH_LONG).show()
           }
            else if (totalTrophies in 1001..1500)
            {
                Toast.makeText(requireContext(),"Congratulations you are a BAR KEEP!",Toast.LENGTH_LONG).show()
           }else if (totalTrophies in 1501..2000){
               Toast.makeText(requireContext(),"Congratulations you are a COWBOY!",Toast.LENGTH_LONG).show()
           }
            else if(totalTrophies > 2001){
               Toast.makeText(requireContext(),"You are currently an SHERIFF!",Toast.LENGTH_LONG).show()
           }

        }
    }




    override fun onCreateView(

        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_trophy_path, container, false)
        TrophyBar = view.findViewById(R.id.TrophyBar)
        CalculateTrophyPath()
        setupBackButton(view)
        CheckRank()
        return view
    }

    private fun setupBackButton(view: View) {
        val backButton = view.findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener {
            // Navigate to the ProfileOverview fragment
            findNavController().navigate(R.id.navigation_ProfileOverview)
        }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment TrophyPathFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            TrophyPathFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}