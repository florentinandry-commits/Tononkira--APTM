package mg.aptm.tononkira;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Typeface;

public class MainActivity extends Activity {

    LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        afficherAccueil();
    }

    private void afficherAccueil() {
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 30, 20, 20);
        layout.setBackgroundColor(0xFFFFFDF7);

        TextView titre = new TextView(this);
        titre.setText("TONONKIRA A.P.T.M.");
        titre.setTextSize(25);
        titre.setTypeface(null, Typeface.BOLD);
        titre.setGravity(Gravity.CENTER);
        titre.setPadding(10, 25, 10, 25);
        layout.addView(titre);

        TextView sousTitre = new TextView(this);
        sousTitre.setText("Tononkira ho an'ny chorale");
        sousTitre.setTextSize(18);
        sousTitre.setGravity(Gravity.CENTER);
        layout.addView(sousTitre);

        EditText recherche = new EditText(this);
        recherche.setHint("Mitady tononkira...");
        layout.addView(recherche);

        Button kyrie = new Button(this);
        kyrie.setText("KYRIE ELEISON");
        layout.addView(kyrie);

        kyrie.setOnClickListener(v -> afficherTononkira());

        setContentView(layout);
    }

    private void afficherTononkira() {
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 25, 20, 20);

        TextView titre = new TextView(this);
        titre.setText("KYRIE ELEISON");
        titre.setTextSize(25);
        titre.setTypeface(null, Typeface.BOLD);
        titre.setGravity(Gravity.CENTER);
        layout.addView(titre);

        TextView info = new TextView(this);
        info.setText(
            "Tononkira KYRIE ELEISON\n\n" +
            "Hampidirina eto ny tononkira feno avy amin'ny Word."
        );
        info.setTextSize(19);
        info.setPadding(10, 30, 10, 30);
        layout.addView(info);

        Button retour = new Button(this);
        retour.setText("HIVERINA");
        layout.addView(retour);
        retour.setOnClickListener(v -> afficherAccueil());

        setContentView(layout);
    }
}
