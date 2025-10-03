package com.jwtian.smartbt;

import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.jwtian.bluetooth.ble.service.BleService;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.InvocationTargetException;
import pub.devrel.easypermissions.EasyPermissions;
import pub.devrel.easypermissions.PermissionRequest;

/* loaded from: classes.dex */
public class FragmentBLE extends Fragment {
    public static final int BLE_MESSAGE_ADD_DEVICE = 1;
    public static final int RC_BLE_AND_LOCATION = 7120;
    private static final String[] mPermissions1 = {"android.permission.BLUETOOTH_SCAN", "android.permission.BLUETOOTH_CONNECT"};
    private static final String[] mPermissions2 = {"android.permission.BLUETOOTH", "android.permission.ACCESS_FINE_LOCATION"};
    private static final String[] mPermissions3 = {"android.permission.BLUETOOTH", "android.permission.ACCESS_COARSE_LOCATION"};
    private BleDevicesAdapter adapter;
    private SmartBT app;
    private ImageView iv_scan;
    private ListView lv_devices;
    OnListItemSelectedListener mListener;
    OnBtnClickListener mcListener;
    private boolean name_start = false;
    private AlertDialog renameDialog;
    Animation scanAnim;
    private Button sib_search;

    public interface OnBtnClickListener {
        void OnBtnClick();
    }

    public interface OnListItemSelectedListener {
        void onListItemSelected(BluetoothDevice bluetoothDevice);
    }

    public static String[] getBLERequiredPermissions() {
        if (Build.VERSION.SDK_INT <= 28) {
            return mPermissions3;
        }
        if (Build.VERSION.SDK_INT <= 30) {
            return mPermissions2;
        }
        return mPermissions1;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.app = (SmartBT) getActivity().getApplicationContext();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.list_devices, (ViewGroup) null);
        if (!BluetoothAdapter.getDefaultAdapter().isEnabled()) {
            Toast.makeText(getActivity(), R.string.bt_enable, 1).show();
        }
        this.scanAnim = AnimationUtils.loadAnimation(getActivity(), R.anim.scan);
        this.scanAnim.setInterpolator(new LinearInterpolator());
        ListView listView = (ListView) viewInflate.findViewById(R.id.lv_devices);
        this.lv_devices = listView;
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.jwtian.smartbt.FragmentBLE.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                if (FragmentBLE.this.name_start) {
                    return;
                }
                BluetoothDevice bluetoothDevice = FragmentBLE.this.adapter.getItem(i).device;
                Log.i("info", "lastAddress->>" + FragmentBLE.this.app.lastAddress);
                Log.i("info", "bd.getAddress().->>" + bluetoothDevice.getAddress());
                if (FragmentBLE.this.app.bleService != null) {
                    FragmentBLE.this.getActivity().unbindService(FragmentBLE.this.app.serviceConnection);
                    FragmentBLE.this.app.bleService = null;
                }
                Log.i("info", "connect 000 app.gattDiscovered >>" + FragmentBLE.this.app.gattDiscovered);
                Log.i("info", "connect 000  other Address>>" + FragmentBLE.this.app.lastAddress);
                Log.i("info", "connect 000  bd.getAddress()>>" + bluetoothDevice.getAddress());
                if (FragmentBLE.this.app.lastAddress != null) {
                    Log.i("info", "connect 000  app.ladetDevice.getAddress()>>" + FragmentBLE.this.app.lastAddress);
                } else {
                    Log.i("info", "connect 000  app.ladetDevice == null");
                }
                if (FragmentBLE.this.app.gattDiscovered && bluetoothDevice.getAddress().equals(FragmentBLE.this.app.lastAddress)) {
                    FragmentBLE.this.addDevice(BluetoothAdapter.getDefaultAdapter().getRemoteDevice(FragmentBLE.this.app.lastAddress), 0, null, false);
                    FragmentBLE.this.adapter.getItem(i).check = false;
                    FragmentBLE.this.adapter.notifyDataSetChanged();
                    FragmentBLE.this.app.gattDiscovered = false;
                    FragmentBLE.this.app.lastAddress = bluetoothDevice.getAddress();
                    Log.i("info", "connect app.gattDiscovered)&&(bd.getAddress().equals(app.lastAddress)   ");
                    return;
                }
                Log.i("info", "connect other Address>>" + FragmentBLE.this.app.lastAddress);
                FragmentBLE.this.app.lastAddress = bluetoothDevice.getAddress();
                Log.i("info", "connect 222 other Address>>" + FragmentBLE.this.app.lastAddress);
                FragmentBLE.this.app.gattDiscovered = false;
                FragmentBLE.this.getActivity().bindService(new Intent(FragmentBLE.this.getActivity().getApplicationContext(), (Class<?>) BleService.class), FragmentBLE.this.app.serviceConnection, 1);
                Toast.makeText(FragmentBLE.this.getActivity().getApplicationContext(), R.string.connecting, 0).show();
            }
        });
        this.lv_devices.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: com.jwtian.smartbt.FragmentBLE.2
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long j) {
                if (FragmentBLE.this.app.bleService == null) {
                    return false;
                }
                FragmentBLE.this.name_start = true;
                FragmentBLE.this.showReameDialog(FragmentBLE.this.adapter.getItem(i).device);
                return false;
            }
        });
        this.sib_search = (Button) viewInflate.findViewById(R.id.sib_search);
        this.iv_scan = (ImageView) viewInflate.findViewById(R.id.iv_scan);
        this.sib_search.setOnClickListener(new View.OnClickListener() { // from class: com.jwtian.smartbt.FragmentBLE.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) throws IllegalAccessException, SecurityException, IllegalArgumentException, InvocationTargetException {
                FragmentBLE.this.adapter.clearAll();
                FragmentBLE.this.initListview();
                new Handler().postDelayed(new Runnable() { // from class: com.jwtian.smartbt.FragmentBLE.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        FragmentBLE.this.app.stopScan();
                        FragmentBLE.this.sib_search.setEnabled(true);
                        FragmentBLE.this.iv_scan.clearAnimation();
                        FragmentBLE.this.iv_scan.setVisibility(8);
                        FragmentBLE.this.sib_search.setVisibility(0);
                        if (FragmentBLE.this.adapter != null) {
                            FragmentBLE.this.adapter.notifyDataSetChanged();
                        }
                    }
                }, 15000L);
            }
        });
        return viewInflate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initListview() throws IllegalAccessException, SecurityException, IllegalArgumentException, InvocationTargetException {
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(getActivity());
        this.app.permissionBLE = defaultSharedPreferences.getInt("permissionBLE", 0);
        if (EasyPermissions.hasPermissions(getActivity(), getBLERequiredPermissions())) {
            clearList();
            this.sib_search.setVisibility(8);
            this.sib_search.setEnabled(false);
            this.app.startScan();
            this.name_start = false;
            this.iv_scan.setVisibility(0);
            Animation animation = this.scanAnim;
            if (animation != null) {
                this.iv_scan.startAnimation(animation);
                return;
            }
            return;
        }
        if (SmartBT.is_huami && this.app.permissionBLE == 0 && this.app.privacyState == 1) {
            this.app.permissionBLE = -1;
            SharedPreferences.Editor editorEdit = PreferenceManager.getDefaultSharedPreferences(getActivity()).edit();
            editorEdit.putInt("permissionBLE", this.app.permissionBLE);
            editorEdit.commit();
            EasyPermissions.requestPermissions(new PermissionRequest.Builder(this, RC_BLE_AND_LOCATION, getBLERequiredPermissions()).setRationale(R.string.ble_permission_rationale).setPositiveButtonText(R.string.ok).setNegativeButtonText(R.string.cancel).setTheme(2131689543).build());
            return;
        }
        if (SmartBT.is_huami) {
            return;
        }
        EasyPermissions.requestPermissions(new PermissionRequest.Builder(this, RC_BLE_AND_LOCATION, getBLERequiredPermissions()).setRationale(R.string.ble_permission_rationale).setPositiveButtonText(R.string.ok).setNegativeButtonText(R.string.cancel).setTheme(2131689543).build());
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle bundle) throws IllegalAccessException, SecurityException, IllegalArgumentException, InvocationTargetException {
        super.onActivityCreated(bundle);
        BleDevicesAdapter bleDevicesAdapter = new BleDevicesAdapter(getActivity());
        this.adapter = bleDevicesAdapter;
        this.lv_devices.setAdapter((ListAdapter) bleDevicesAdapter);
        initListview();
        new Handler().postDelayed(new Runnable() { // from class: com.jwtian.smartbt.FragmentBLE.4
            @Override // java.lang.Runnable
            public void run() {
                FragmentBLE.this.app.stopScan();
                FragmentBLE.this.sib_search.setEnabled(true);
                FragmentBLE.this.iv_scan.clearAnimation();
                FragmentBLE.this.iv_scan.setVisibility(8);
                FragmentBLE.this.sib_search.setVisibility(0);
                if (FragmentBLE.this.adapter != null) {
                    FragmentBLE.this.adapter.notifyDataSetChanged();
                }
            }
        }, 8000L);
        if (this.app.gattDiscovered && BluetoothAdapter.checkBluetoothAddress(this.app.lastAddress)) {
            String bleDeviceName = this.app.getBleDeviceName(BluetoothAdapter.getDefaultAdapter().getRemoteDevice(this.app.lastAddress));
            if (bleDeviceName != null) {
                addDevice1(BluetoothAdapter.getDefaultAdapter().getRemoteDevice(this.app.lastAddress), bleDeviceName, 0, null, true);
            } else {
                addDevice(BluetoothAdapter.getDefaultAdapter().getRemoteDevice(this.app.lastAddress), 0, null, true);
            }
        }
        this.lv_devices.setVisibility(0);
        this.adapter.notifyDataSetChanged();
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
    }

    public void clearList() {
        this.adapter.clear();
        this.app.blenameclear();
        this.adapter.notifyDataSetChanged();
    }

    public void clearAll() {
        this.adapter.clearAll();
        this.adapter.notifyDataSetChanged();
    }

    public void addDevice(BluetoothDevice bluetoothDevice, int i, String str, boolean z) {
        BleDevicesAdapter bleDevicesAdapter;
        SmartBT smartBT = this.app;
        if (smartBT == null || (bleDevicesAdapter = this.adapter) == null) {
            return;
        }
        bleDevicesAdapter.addDevice(bluetoothDevice, smartBT.btNameList.get(bluetoothDevice.getAddress()), i, str, z);
        this.adapter.notifyDataSetChanged();
    }

    public void addDevice1(BluetoothDevice bluetoothDevice, String str, int i, String str2, boolean z) {
        this.adapter.addDevice(bluetoothDevice, str, i, str2, z);
        this.adapter.notifyDataSetChanged();
    }

    public void setDeviceCheck(BluetoothDevice bluetoothDevice, boolean z) {
        this.adapter.setDeviceCheck(bluetoothDevice, z);
        this.adapter.notifyDataSetChanged();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showReameDialog(BluetoothDevice bluetoothDevice) {
        final EditText editText = new EditText(getActivity());
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(R.string.rename).setView(editText).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.jwtian.smartbt.FragmentBLE.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) throws UnsupportedEncodingException {
                String string = editText.getText().toString();
                if (string.length() > 0) {
                    FragmentBLE.this.renameDialog.dismiss();
                    byte bCOMMAND_HI = (byte) SmartBTCommand.COMMAND_HI(SmartBTCommand.SLAVE_SET_BT_NAME);
                    byte bCOMMAND_LO = (byte) SmartBTCommand.COMMAND_LO(SmartBTCommand.SLAVE_SET_BT_NAME);
                    byte[] bytes = new byte[string.length() * 2];
                    try {
                        bytes = string.getBytes("UTF-16BE");
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                    byte[] bArr = new byte[bytes.length + 2];
                    bArr[0] = bCOMMAND_HI;
                    bArr[1] = bCOMMAND_LO;
                    for (int i2 = 0; i2 < string.length() * 2; i2++) {
                        bArr[i2 + 2] = bytes[i2];
                    }
                    FragmentBLE.this.name_start = false;
                    FragmentBLE.this.app.commandsendBytes(bArr);
                }
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.jwtian.smartbt.FragmentBLE.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                FragmentBLE.this.renameDialog.dismiss();
            }
        });
        this.renameDialog = builder.show();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        this.adapter.notifyDataSetChanged();
    }
}
