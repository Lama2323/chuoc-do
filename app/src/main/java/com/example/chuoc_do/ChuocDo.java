package com.example.chuoc_do;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

public class ChuocDo extends AppCompatActivity {

	EditText etTienCam, etNgayCam, etLaiSuat;
	Button btnTinhTien, btnXoa;
	TextView tvSoNgayCam, tvTienTong, tvTienLai;

	private DecimalFormat currencyFormatter = new DecimalFormat("#,###");
	private DateTimeFormatter dateFormatterInput = DateTimeFormatter.ofPattern("ddMMyyyy");

	private boolean isFormattingTienCam = false;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_chuoc_do);

		// Ánh xạ View
		etTienCam = findViewById(R.id.etTienCam);
		etNgayCam = findViewById(R.id.etNgayCam);
		etLaiSuat = findViewById(R.id.etLaiSuat);
		btnTinhTien = findViewById(R.id.btnTinhTien);
		btnXoa = findViewById(R.id.btnXoa);
		tvSoNgayCam = findViewById(R.id.tvSoNgayCam);
		tvTienLai = findViewById(R.id.tvTienLai);
		tvTienTong = findViewById(R.id.tvTienTong);

		setupTienCamWatcher();
		setupLaiSuatWatcher();
		setupButtonClickListeners();
	}

	private void setupTienCamWatcher() {
		etTienCam.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
			}

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
			}

			@Override
			public void afterTextChanged(Editable s) {
				if (isFormattingTienCam) return;
				isFormattingTienCam = true;

				String originalString = s.toString();
				long longval;

				try {
					String cleanString = originalString.replaceAll("[.,]", "");
					if (!cleanString.isEmpty()) {
						longval = Long.parseLong(cleanString);
						String formattedString = currencyFormatter.format(longval);
						etTienCam.setText(formattedString);
						etTienCam.setSelection(formattedString.length());
						updateDefaultInterestRate(longval);
					} else {
						etTienCam.setText("");
						updateDefaultInterestRate(0);
					}
				} catch (NumberFormatException nfe) {
					Log.e("TienCamWatcher", "Could not parse " + originalString);
				} finally {
					isFormattingTienCam = false;
				}
			}
		});
	}

	private void setupLaiSuatWatcher() {

	}

	private void setupButtonClickListeners() {
		btnXoa.setOnClickListener(v -> clearFields());
		btnTinhTien.setOnClickListener(v -> calculateResult());
	}

	private void updateDefaultInterestRate(long amount) {
		if (etLaiSuat.hasFocus()) {
			return;
		}

		if (amount > 0 && amount < 10000000) {
			etLaiSuat.setText("3");
		} else if (amount >= 10000000) {
			etLaiSuat.setText("2");
		}

		if (!etLaiSuat.getText().toString().isEmpty()) {
			etLaiSuat.setSelection(etLaiSuat.getText().length());
		}
	}

	private void clearFields() {
		etTienCam.setText("");
		etNgayCam.setText("");
		etLaiSuat.setText("");
		tvSoNgayCam.setText("Số ngày cầm: ");
		tvSoNgayCam.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
		tvTienLai.setText("Lãi: ");
		tvTienTong.setText("Tổng: "); // Giữ nguyên label "Tổng:"
		etTienCam.requestFocus();
	}

	private void calculateResult() {
		// 1. Lấy và làm sạch dữ liệu đầu vào
		String tienCamStr = etTienCam.getText().toString().replaceAll("[.,]", "");
		String ngayCamStr = etNgayCam.getText().toString();
		String laiSuatStr = etLaiSuat.getText().toString();

		// 2. Validate dữ liệu cơ bản
		if (tienCamStr.isEmpty() || ngayCamStr.isEmpty() || laiSuatStr.isEmpty()) {
			Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
			return;
		}
		if (ngayCamStr.length() != 8) {
			// Sửa lại message cho đúng yêu cầu nhập ddmmyyyy
			Toast.makeText(this, "Ngày cầm phải đủ 8 chữ số (ddmmyyyy)", Toast.LENGTH_SHORT).show();
			return;
		}

		// 3. Parse dữ liệu và kiểm tra tính hợp lệ
		long tienVon;
		double laiSuatThang;
		LocalDate ngayCamDate;
		LocalDate homNay = LocalDate.now();

		try {
			tienVon = Long.parseLong(tienCamStr);
			laiSuatThang = Double.parseDouble(laiSuatStr);
			ngayCamDate = LocalDate.parse(ngayCamStr, dateFormatterInput);

			if (ngayCamDate.isAfter(homNay)) {
				Toast.makeText(this, "Ngày cầm không thể ở tương lai", Toast.LENGTH_SHORT).show();
				return;
			}
			if (tienVon <= 0 || laiSuatThang < 0) {
				Toast.makeText(this, "Số tiền phải > 0 và lãi suất phải >= 0", Toast.LENGTH_SHORT).show();
				return;
			}

		} catch (NumberFormatException e) {
			Toast.makeText(this, "Số tiền hoặc lãi suất không hợp lệ", Toast.LENGTH_SHORT).show();
			Log.e("Calculate", "Error parsing number", e);
			return;
		} catch (DateTimeParseException e) {
			// Sửa lại message cho đúng yêu cầu nhập ddmmyyyy
			Toast.makeText(this, "Định dạng ngày cầm không hợp lệ (phải là ddmmyyyy, ví dụ: 14032025)", Toast.LENGTH_LONG).show();
			Log.e("Calculate", "Error parsing date (ddmmyyyy)", e);
			return;
		} catch (Exception e) {
			Toast.makeText(this, "Đã xảy ra lỗi không xác định", Toast.LENGTH_SHORT).show();
			Log.e("Calculate", "Unknown error", e);
			return;
		}

		// 4. Tính số ngày cầm (bao gồm cả ngày cầm)
		long soNgayCam = ChronoUnit.DAYS.between(ngayCamDate, homNay) + 1;
		if (soNgayCam <= 0) { // Đảm bảo ít nhất là 1 ngày nếu ngày cầm là hôm nay
			soNgayCam = 1;
		}

		// --- *** THAY ĐỔI LOGIC TÍNH LÃI Ở ĐÂY *** ---
		double tienLai;
		// Tính theo lãi suất ngày (giả sử 1 tháng = 30 ngày)
		double laiSuatNgay = (laiSuatThang / 100.0) / 30.0;
		tienLai = tienVon * laiSuatNgay * soNgayCam;
		Log.d("CalculateInterest", "Lãi suất ngày = " + laiSuatNgay + ", Tổng lãi = " + tienLai);
		// --- KẾT THÚC THAY ĐỔI LOGIC TÍNH LÃI ---

		// 6. Tính tổng tiền
		double tienTong = tienVon + tienLai;

		// 7. Hiển thị kết quả
		if (soNgayCam < 10) {
			// Nếu số ngày cầm < 10, hiển thị thông báo màu đỏ
			tvSoNgayCam.setText("Số ngày cầm: " + soNgayCam + " (cầm dưới 10 ngày)");
			tvSoNgayCam.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
		} else {
			tvSoNgayCam.setText("Số ngày cầm: " + soNgayCam);
			tvSoNgayCam.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
		}
		tvTienLai.setText("Lãi: " + currencyFormatter.format(Math.round(tienLai)));
		tvTienTong.setText("Tổng: " + currencyFormatter.format(Math.round(tienTong)));


	}
}