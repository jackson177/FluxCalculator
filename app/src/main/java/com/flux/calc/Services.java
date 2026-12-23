package com.flux.calc;
import org.json.*;import java.net.*;import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;
public final class Services {
 static JSONObject request(String url,JSONObject body,Map<String,String> headers)throws Exception{
  HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(12000);c.setReadTimeout(35000);c.setInstanceFollowRedirects(false);for(Map.Entry<String,String> h:headers.entrySet())c.setRequestProperty(h.getKey(),h.getValue());
  try{if(body!=null){c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");try(OutputStream o=c.getOutputStream()){o.write(body.toString().getBytes(StandardCharsets.UTF_8));}}
  int status=c.getResponseCode();if(status<200||status>=300)throw new IOException("Provider returned HTTP "+status+". Check your API key, model and quota.");try(InputStream in=c.getInputStream()){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>8_000_000)throw new IOException("Response too large");}return new JSONObject(out.toString("UTF-8"));}}finally{c.disconnect();}
 }
 static JSONObject obj(Object... v)throws JSONException{JSONObject o=new JSONObject();for(int i=0;i<v.length;i+=2)o.put((String)v[i],v[i+1]);return o;}
 static JSONArray arr(Object... v){JSONArray a=new JSONArray();for(Object x:v)a.put(x);return a;}
 static JSONObject rates(boolean backup)throws Exception{JSONObject d=request(backup?"https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json":"https://open.er-api.com/v6/latest/USD",null,Collections.emptyMap());JSONObject r=backup?d.getJSONObject("usd"):d.getJSONObject("rates"),clean=new JSONObject();Iterator<String> it=r.keys();while(it.hasNext()){String k=it.next();double n=r.optDouble(k);if(k.matches("[A-Za-z]{3}")&&n>0&&Double.isFinite(n))clean.put(k.toUpperCase(Locale.ROOT),n);}if(clean.length()<20)throw new IOException("Invalid rates");return obj("r",clean,"d",backup?d.optString("date"):d.optString("time_last_update_utc"),"source",backup?"Live · fawazahmed0 currency-api":"Live · Rates by Exchange Rate API");}
 static JSONObject ask(String provider,String key,String model,String q,String img,boolean deg)throws Exception{
  String sys="You are a math tutor. Angle mode: "+(deg?"degrees":"radians")+". Reply ONLY with JSON {\"steps\":[\"...\"],\"ans\":\"...\"}. Plain text, short steps, no markdown.";String txt=q.isEmpty()?"Solve the problem in the image.":q;JSONObject j=providerJson(provider,key,model,sys,txt,img);JSONArray steps=j.getJSONArray("steps");if(steps.length()==0||j.getString("ans").isEmpty())throw new IOException("Unexpected AI response");return j;
 }
 static String recognize(String provider,String key,String model,String img)throws Exception{
  JSONObject answer=providerJson(provider,key,model,"Transcribe the mathematical expression in the image. Do not solve it. Return JSON only: {\"equation\":\"...\"}. Use plain expression notation, fractions as (a)/(b), powers as ^, parentheses, x variables, and ordinary operators. If illegible, return an empty equation.","Transcribe the selected equation only.",img);
  String eq=answer.optString("equation").trim();if(eq.isEmpty())throw new IOException("No readable equation detected. You can type it manually.");return eq;
 }
 static JSONObject providerJson(String provider,String key,String model,String sys,String txt,String img)throws Exception{
  JSONObject d;String out;Map<String,String> hdr=new HashMap<>();
  if(provider.equals("Google Gemini")){if(!model.matches("[A-Za-z0-9_.-]+"))throw new Exception("Invalid Gemini model name");hdr.put("x-goog-api-key",key);JSONArray parts=arr(obj("text",txt));if(img!=null)parts.put(obj("inlineData",obj("mimeType","image/jpeg","data",img)));d=request("https://generativelanguage.googleapis.com/v1beta/models/"+model+":generateContent",obj("systemInstruction",obj("parts",arr(obj("text",sys))),"contents",arr(obj("parts",parts)),"generationConfig",obj("responseMimeType","application/json")),hdr);out=d.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");}
  else if(provider.equals("OpenAI")){hdr.put("Authorization","Bearer "+key);JSONArray parts=arr(obj("type","text","text",txt));if(img!=null)parts.put(obj("type","image_url","image_url",obj("url","data:image/jpeg;base64,"+img)));d=request("https://api.openai.com/v1/chat/completions",obj("model",model,"response_format",obj("type","json_object"),"messages",arr(obj("role","system","content",sys),obj("role","user","content",parts))),hdr);out=d.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");}
  else {hdr.put("x-api-key",key);hdr.put("anthropic-version","2023-06-01");JSONArray parts=arr(obj("type","text","text",txt));if(img!=null)parts.put(obj("type","image","source",obj("type","base64","media_type","image/jpeg","data",img)));d=request("https://api.anthropic.com/v1/messages",obj("model",model,"system",sys,"max_tokens",1800,"messages",arr(obj("role","user","content",parts))),hdr);out=d.getJSONArray("content").getJSONObject(0).getString("text");}
  return new JSONObject(out.replace(" ```json","").replace("```json","").replace("```","").trim());
 }
 static JSONObject local(String q,boolean deg)throws Exception{
  if(q.contains("=")){
   if(QuadraticEquation.looksQuadratic(q)){
    try{return QuadraticEquation.solve(q);}catch(IllegalArgumentException e){if(!"LINEAR_FALLBACK".equals(e.getMessage()))throw e;}
   }
   String[] s=q.split("=",-1);if(s.length!=2)throw new Exception("Enter a linear or quadratic equation.");LinearEquation.Term t=LinearEquation.difference(s[0],s[1]);java.math.BigDecimal x=LinearEquation.solve(s[0],s[1]);return obj("steps",arr("Move all terms to one side: "+s[0]+" − ("+s[1]+") = 0","Collect terms: "+MathEngine.fmt(t.a)+"x + "+MathEngine.fmt(t.b)+" = 0","Isolate x: x = "+MathEngine.fmt(t.b.negate())+" ÷ "+MathEngine.fmt(t.a)),"ans","x = "+MathEngine.fmt(x));
  }
  java.math.BigDecimal r=MathEngine.decimal(q,deg);return obj("steps",arr("Read the expression: "+q,"Apply brackets, powers, multiplication and division, then addition and subtraction.","Evaluate the expression."),"ans","= "+MathEngine.fmt(r));
 }
}
