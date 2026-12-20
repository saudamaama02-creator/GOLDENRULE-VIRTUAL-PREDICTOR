package com.goldenrule.predictor;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {

    private final int gold = Color.rgb(212,175,55);
    private final int black = Color.rgb(12,12,16);
    private final String STORE = "GR_MATCH_DATABASE";
    private LinearLayout screen;
    private TextView dashboard;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        showHome();
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(12,12,12,12);
        return t;
    }

    private void button(LinearLayout parent, String name, Runnable action) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextColor(black);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));
        parent.addView(b);
        b.setOnClickListener(v -> action.run());
    }

    private void showHome() {
        screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setPadding(18,25,18,25);
        screen.setBackgroundColor(black);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(screen);

        TextView title = text("GOLDENRULE",30,gold);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null,1);
        screen.addView(title);

        TextView subtitle = text("VIRTUAL PREDICTOR  V1.0",15,Color.WHITE);
        subtitle.setGravity(Gravity.CENTER);
        screen.addView(subtitle);

        dashboard = text("",16,Color.WHITE);
        screen.addView(dashboard);
        refreshDashboard();

        button(screen,"ADD MATCH RESULT",this::addMatch);
        button(screen,"VIEW SAVED MATCHES",this::viewMatches);
        button(screen,"ANALYSE RESULTS",this::analyse);
        button(screen,"CLEAR ALL MATCH DATA",this::confirmClear);

        TextView note = text(
            "Analysis uses only the results you enter. " +
            "It cannot reveal or predict an RNG outcome with certainty.",
            13,Color.LTGRAY);
        screen.addView(note);

        setContentView(scroll);
    }

    private JSONArray getMatches() {
        try {
            String saved = getSharedPreferences(STORE,0)
                .getString("matches","[]");
            return new JSONArray(saved);
        } catch(Exception e) {
            return new JSONArray();
        }
    }

    private void saveMatches(JSONArray data) {
        getSharedPreferences(STORE,0).edit()
            .putString("matches",data.toString()).apply();
        refreshDashboard();
    }

    private void refreshDashboard() {
        int n = getMatches().length();
        if(dashboard != null)
            dashboard.setText(
                "\nMATCH DATABASE\n" +
                "Saved results: " + n +
                "\nStorage: On this phone\n"
            );
    }

    private EditText field(String hint, boolean numeric) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.LTGRAY);
        e.setPadding(12,8,12,8);
        if(numeric) e.setInputType(2);
        return e;
    }

    private void addMatch() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(15,5,15,5);

        EditText league = field("League ID (10839 or 10840)",true);
        league.setText("10839");
        EditText week = field("Week number",true);
        EditText home = field("Home team",false);
        EditText away = field("Away team",false);
        EditText hg = field("Home goals",true);
        EditText ag = field("Away goals",true);

        form.addView(league);
        form.addView(week);
        form.addView(home);
        form.addView(away);
        form.addView(hg);
        form.addView(ag);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("ADD VERIFIED MATCH RESULT")
            .setView(form)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save",null)
            .create();

        dialog.setOnShowListener(v -> dialog.getButton(-1)
            .setOnClickListener(w -> {
                try {
                    String lid = league.getText().toString().trim();
                    String wk = week.getText().toString().trim();
                    String h = home.getText().toString().trim();
                    String a = away.getText().toString().trim();

                    if(lid.isEmpty() || wk.isEmpty() ||
                       h.isEmpty() || a.isEmpty() ||
                       hg.getText().toString().isEmpty() ||
                       ag.getText().toString().isEmpty())
                        throw new Exception("Complete every field.");

                    int x = Integer.parseInt(hg.getText().toString());
                    int y = Integer.parseInt(ag.getText().toString());

                    if(x < 0 || y < 0 || x > 30 || y > 30)
                        throw new Exception("Check the goal values.");

                    JSONArray data = getMatches();
                    JSONObject match = new JSONObject();
                    match.put("league",lid);
                    match.put("week",wk);
                    match.put("home",h);
                    match.put("away",a);
                    match.put("hg",x);
                    match.put("ag",y);
                    match.put("date",System.currentTimeMillis());
                    data.put(match);
                    saveMatches(data);

                    dialog.dismiss();
                    Toast.makeText(this,"Match result saved!",Toast.LENGTH_LONG).show();

                } catch(Exception e) {
                    Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();
                }
            }));

        dialog.show();
    }

    private void viewMatches() {
        JSONArray data = getMatches();
        StringBuilder out = new StringBuilder();

        if(data.length()==0) {
            out.append("No results saved yet.");
        }

        for(int i=data.length()-1;i>=0;i--) {
            JSONObject m=data.optJSONObject(i);
            if(m==null) continue;
            out.append("League ").append(m.optString("league"))
               .append(" | Week ").append(m.optString("week"))
               .append("\n")
               .append(m.optString("home")).append(" ")
               .append(m.optInt("hg")).append(" - ")
               .append(m.optInt("ag")).append(" ")
               .append(m.optString("away"))
               .append("\n\n");
        }

        new AlertDialog.Builder(this)
            .setTitle("SAVED MATCH RESULTS")
            .setMessage(out.toString())
            .setPositiveButton("Close",null)
            .show();
    }

    private void analyse() {
        JSONArray data=getMatches();
        int n=data.length();

        if(n==0) {
            message("No data available",
                "Add verified match results before analysis.");
            return;
        }

        int hw=0,draw=0,aw=0,over=0,btts=0;
        HashMap<String,Integer> scores=new HashMap<>();

        for(int i=0;i<n;i++) {
            JSONObject m=data.optJSONObject(i);
            if(m==null) continue;
            int x=m.optInt("hg");
            int y=m.optInt("ag");

            if(x>y) hw++;
            else if(x==y) draw++;
            else aw++;

            if(x+y>2) over++;
            if(x>0 && y>0) btts++;

            String score=x+"-"+y;
            scores.put(score,scores.getOrDefault(score,0)+1);
        }

        StringBuilder result=new StringBuilder();
        result.append("HISTORICAL ANALYSIS\n\n")
              .append("Matches analysed: ").append(n)
              .append("\n\n1X2 FREQUENCIES\n")
              .append(percent("Home win",hw,n))
              .append(percent("Draw",draw,n))
              .append(percent("Away win",aw,n))
              .append("\nGOAL MARKETS\n")
              .append(percent("Over 2.5 goals",over,n))
              .append(percent("Both teams scored",btts,n));

        int dc1=hw+draw;
        int dc2=draw+aw;
        int dc3=hw+aw;

        result.append("\nDOUBLE CHANCE FREQUENCIES\n")
              .append(percent("1X",dc1,n))
              .append(percent("X2",dc2,n))
              .append(percent("12",dc3,n));

        String best="";
        int bestCount=0;
        for(String s:scores.keySet()) {
            if(scores.get(s)>bestCount) {
                best=s;
                bestCount=scores.get(s);
            }
        }

        result.append("\nMOST FREQUENT SCORE\n")
              .append(best).append(" (")
              .append(bestCount).append("/")
              .append(n).append(")");

        result.append("\n\nCAUTIOUS SELECTION REVIEW\n");

        if(n<5) {
            result.append("Insufficient history for selections. ")
                  .append("Collect at least 5 results first.");
        } else {
            int shown=0;
            int[] counts={over,btts,hw,draw,aw,dc1,dc2,dc3};
            String[] names={
                "Over 2.5","BTTS","Home win","Draw","Away win",
                "Double Chance 1X","Double Chance X2","Double Chance 12"
            };

            Integer[] order={0,1,2,3,4,5,6,7};
            Arrays.sort(order,(a,b)->Integer.compare(counts[b],counts[a]));

            for(int idx:order) {
                if(counts[idx]*100.0/n>=60 && shown<3) {
                    result.append("\n")
                          .append(names[idx])
                          .append(" — ")
                          .append(counts[idx]*100/n)
                          .append("% historical frequency");
                    shown++;
                }
            }

            if(shown==0)
                result.append("No market reached the 60% historical threshold.");
        }

        result.append("\n\nIMPORTANT: These are historical frequencies, ")
              .append("not future probabilities or guaranteed predictions. ")
              .append("Past virtual results may be RNG-generated.");

        new AlertDialog.Builder(this)
            .setTitle("GOLDENRULE ANALYSIS")
            .setMessage(result.toString())
            .setPositiveButton("Close",null)
            .show();
    }

    private String percent(String name,int value,int total) {
        return name+": "+value+"/"+total+
            " ("+(value*100/total)+"%)\n";
    }

    private void message(String title,String body) {
        new AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(body)
            .setPositiveButton("OK",null)
            .show();
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
            .setTitle("Clear saved results?")
            .setMessage("This deletes the match history stored inside this app.")
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Delete",(d,w)->{
                saveMatches(new JSONArray());
                Toast.makeText(this,"Match history cleared",Toast.LENGTH_SHORT).show();
            }).show();
    }
}
