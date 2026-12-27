package com.flux.calc;
import android.widget.EditText;import android.view.*;
/** Actual native cursor/selection with the calculator keypad as the default input. */
final class ExpressionEdit extends EditText {
 final MainActivity a;boolean syncing;
 ExpressionEdit(MainActivity a){super(a);this.a=a;GroupedInput.attach(this);setSingleLine(true);setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(4096)});setTextColor(a.mut);setTextSize(24);DeviceFont.apply(this,false);setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);setBackgroundColor(android.graphics.Color.TRANSPARENT);setPadding(a.d(4),0,a.d(3),0);setShowSoftInputOnFocus(false);setSelectAllOnFocus(false);setHorizontallyScrolling(true);setHint("0");setHintTextColor(a.mut);setContentDescription("Editable expression");}
 @Override protected void onSelectionChanged(int start,int end){super.onSelectionChanged(start,end);if(a!=null&&!syncing){a.cursorStart=start;a.cursorEnd=end;if(start!=end||end!=length())a.justEq=false;}}
 void sync(String text,int start,int end){syncing=true;try{if(!getText().toString().equals(text))setText(text);int len=length();setSelection(Math.max(0,Math.min(start,len)),Math.max(0,Math.min(end,len)));}finally{syncing=false;}}
}
