package com.onyx.updater;

import android.os.Bundle;

import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Settings UI integration starting point.
 *
 * Wire this fragment into the target crDroid Settings navigation and adapt
 * the preference APIs/imports to that branch. Network calls run off the UI
 * thread. This screen intentionally has no raw-image flashing action.
 */
public class OnyxSystemUpdaterFragment extends PreferenceFragmentCompat {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final GitHubGsiReleaseRepository repository =
            new GitHubGsiReleaseRepository();

    private Preference statusPreference;
    private Preference releasesPreference;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(requireContext());
        setPreferenceScreen(screen);

        statusPreference = new Preference(requireContext());
        statusPreference.setTitle("System updater");
        statusPreference.setSummary("Checking Doze-off GitHub releases…");
        statusPreference.setSelectable(false);
        screen.addPreference(statusPreference);

        releasesPreference = new Preference(requireContext());
        releasesPreference.setTitle("Available releases");
        releasesPreference.setSummary("Release details will appear here.");
        releasesPreference.setSelectable(false);
        screen.addPreference(releasesPreference);

        loadReleases();
    }

    private void loadReleases() {
        executor.execute(() -> {
            try {
                List<GitHubGsiReleaseRepository.Release> releases =
                        repository.fetchReleases();
                String summary = releases.isEmpty()
                        ? "No published releases were found."
                        : releases.size() + " published release(s) found. Latest: "
                            + releases.get(0).title + " (" + releases.get(0).tag + ")";
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    if (!isAdded()) return;
                    statusPreference.setSummary("Release check complete.");
                    releasesPreference.setSummary(summary
                            + "\nOpen the release page to review assets and changelog.");
                    releasesPreference.setIntent(null);
                });
            } catch (Exception error) {
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    if (!isAdded()) return;
                    statusPreference.setSummary("Could not check for updates: "
                            + error.getMessage());
                });
            }
        });
    }

    @Override
    public void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
