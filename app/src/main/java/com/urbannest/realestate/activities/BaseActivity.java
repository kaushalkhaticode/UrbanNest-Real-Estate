package com.urbannest.realestate.activities;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;
import com.urbannest.realestate.R;
import com.urbannest.realestate.UrbanNestApp;
import com.urbannest.realestate.databinding.IncludeProgressBinding;
import com.urbannest.realestate.utils.ExternalLinks;
import com.urbannest.realestate.utils.ExternalNavigator;

/** Shared toolbar, progress header and resource links for the six workflow screens. */
public abstract class BaseActivity extends AppCompatActivity {

    protected UrbanNestApp app() {
        return (UrbanNestApp) getApplication();
    }

    protected void setupToolbar(MaterialToolbar toolbar, @StringRes int titleRes) {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(titleRes);
        }
    }

    protected void bindProgress(IncludeProgressBinding progress, int step, @StringRes int nameRes) {
        progress.stepLabel.setText(getString(R.string.step_format, step, 6));
        progress.stepName.setText(nameRes);
        progress.stepProgress.setMax(6);
        progress.stepProgress.setProgressCompat(step, false);
        progress.stepProgress.setContentDescription(getString(R.string.step_format, step, 6));
    }

    protected void showMessage(View anchor, @StringRes int messageRes) {
        Snackbar.make(anchor, messageRes, Snackbar.LENGTH_LONG).show();
    }

    protected void showMessage(View anchor, String message) {
        Snackbar.make(anchor, message, Snackbar.LENGTH_LONG).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_resources, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_service_nsw) {
            ExternalNavigator.openWebsite(this, ExternalLinks.SERVICE_NSW);
            return true;
        }
        if (id == R.id.action_nsw_gov) {
            ExternalNavigator.openWebsite(this, ExternalLinks.NSW_GOV);
            return true;
        }
        if (id == R.id.action_fair_trading) {
            ExternalNavigator.openWebsite(this, ExternalLinks.FAIR_TRADING);
            return true;
        }
        if (id == R.id.action_austrac) {
            ExternalNavigator.openWebsite(this, ExternalLinks.AUSTRAC);
            return true;
        }
        if (id == R.id.action_ses) {
            ExternalNavigator.openWebsite(this, ExternalLinks.SES_NSW);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
