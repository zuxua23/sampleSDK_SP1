package densowave.com.DensoScannerSDK_demo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.TextView;

import com.densowave.scannersdk.Common.CommException;
import com.densowave.scannersdk.Common.CommManager;
import com.densowave.scannersdk.Common.CommScanner;
import com.densowave.scannersdk.Listener.ScannerAcceptStatusListener;

/**
 * Main Activity that opens when starting
 * It corresponds to the Home screen
 */
public class MainActivity extends BaseActivity implements ScannerAcceptStatusListener {
    
    private static final String TAG = "DEMO_SP1";
    // The key value to exchange data with Service
    public static final String serviceKey = "serviceParam";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    
        Log.d(TAG, "onCreate ");
        // Set the TOP-Activity
        setTopActivity(true);

        setContentView(R.layout.activity_main);

        // Set the application program version
        TextView appVersionTextView = (TextView) findViewById(R.id.app_version);
        appVersionTextView.setText(getString(R.string.app_version_format, BuildConfig.VERSION_NAME));
        
        // Service is started in the back ground.
        super.startService();

        // Setup takes time, so set up AudioTrack at the timing of application startup
        // Memory is not subject to much pressure, always keep AudioTrack during application execution
        BeepAudioTracks.setupAudioTracks(getResources());
    }

    @Override
    protected void onResume(){
        super.onResume();
        Log.d(TAG, "onResume ");
        // Connect it not connected when displaying the screen
        TextView connectionStatusTextView = (TextView) findViewById(R.id.connection_status);
        if (!super.isCommScanner()) {
            CommManager.addAcceptStatusListener(this);
            CommManager.startAccept();
            // Draw connection status if not connected
            connectionStatusTextView.setText(getString(R.string.waiting_for_connection));
        } else {
            if (commScanner != null) {
                connectionStatusTextView.setText(commScanner.getBTLocalName());
            } else {
                connectionStatusTextView.setText("");
            }
        }
    }
    
    @Override
    protected void onPause() {
        Log.d(TAG, "onPause ");

        // Abort the connection request
        CommManager.endAccept();
        CommManager.removeAcceptStatusListener(this);
        super.onPause();
    }

    @Override
    protected void onDestroy() {

        // Release without forgetting AudioTrack
        BeepAudioTracks.releaseAudioTracks();

        if (super.isCommScanner()) {
            super.disconnectCommScanner();
        }
        // Abort the connection request
        CommManager.endAccept();

        super.onDestroy();
    }
   
    /**
     * When Home button is pressed
     */
    @Override
    public void onUserLeaveHint() {
    }

    /**
     * Key event
     * @param keyCode
     * @param event
     * @return
     */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch(keyCode){
            // When the Return button is pressed
            case KeyEvent.KEYCODE_BACK:
                CommManager.endAccept();
                CommManager.removeAcceptStatusListener(MainActivity.this);
                finish();
                return true;
        }
        return false;
    }
    
    /**
     * Processing when clicking
     * All the touch events in Activity are controlled by this
     * @param view Clicked View
     */
    public void onClick(View view) {
        // Transition to each Activity.
        Intent intent;
        switch (view.getId()) {
            case R.id.button_rapid_read:
                intent = new Intent(getApplication(), RapidReadActivity.class);
                break;
            case R.id.button_inventory:
                intent = new Intent(getApplication(), InventoryActivity.class);
                break;
            case R.id.button_barcode:
                intent = new Intent(getApplication(), BarcodeActivity.class);
                break;
            case R.id.button_settings:
                intent = new Intent(getApplication(), SettingsActivity.class);
                break;
            case R.id.button_locate_tag:
                intent = new Intent(getApplication(), LocateTagActivity.class);
                break;
            case R.id.button_pre_filters:
                intent = new Intent(getApplication(), PreFiltersActivity.class);
                break;
            case R.id.button_compare_master:
                intent = new Intent(getApplication(), CompareMasterActivity.class);
                break;
            case R.id.button_navigation_tag:
                intent = new Intent(getApplication(), NavigationTagActivity.class);
                break;
            default:
                return;
        }
        // Abort the connection request
        CommManager.endAccept();
        CommManager.removeAcceptStatusListener(MainActivity.this);

        startActivity(intent);
    }

    /**
     * SP1 connection event
     * @param mCommScanner comm scanner
     */
    @Override
    public void OnScannerAppeared(CommScanner mCommScanner) {
        boolean successFlag = false;
        try {
            mCommScanner.claim();
            // Abort the connection request
            CommManager.endAccept();
            CommManager.removeAcceptStatusListener(MainActivity.this);
            successFlag = true;
        } catch (CommException e) {
            e.printStackTrace();
        }

        try {
            super.setConnectedCommScanner(mCommScanner);
            commScanner = getCommScanner();
            //commScanner = getCommScanner();
            // Displey BTLocalName of the connected scanner in the screen
            // Run on UI Thread using runOnUIThread
            final boolean finalSuccessFlag = successFlag;
            final String btLocalName = commScanner.getBTLocalName();
            this.runOnUiThread(new Runnable() {
                @Override
                public void run () {
                    TextView connectionStatusTextView = (TextView) findViewById(R.id.connection_status);
                    if (finalSuccessFlag) {
                        connectionStatusTextView.setText(btLocalName);
                    } else {
                        connectionStatusTextView.setText(getString(R.string.connection_error));
                    }
                }
            });
            // (STR) ADD CODE SHOW TOAST VERSION SP1 20181129
            if (commScanner.getVersion().contains("Ver. ")) {
                final String verSP1 = commScanner.getVersion().replaceAll("Ver. ","");
                Thread thread = new Thread(new Runnable() {
                    @Override
                    public void run () {
                        final String text = String.format(getString(R.string.E_MSG_VERSION_SP1), verSP1);
                        if ("1.02".compareTo(verSP1) >= 0) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run () {
                                    MainActivity.super.showMessage(text);
                                }
                            });
                        }
                    }
                });
                thread.start();
            }
            // (END) ADD CODE SHOW TOAST VERSION SP1 20181129
        } catch (Exception e) {
            Log.d(TAG, "Exception " + e.getMessage());
        }
   }
}
