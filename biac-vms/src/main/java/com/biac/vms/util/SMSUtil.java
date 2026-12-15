package com.biac.vms.util;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.stereotype.Component;

@Component
public class SMSUtil {

	public Integer getRandomNumber() {
		
		Double random = Math.random();
		random = random * 1000 * 1000;
		return random.intValue();
	}
	
	public int sendMessage(String mobile, int randomNumber,String ValidityDate) {
		
		CloseableHttpClient client = null;
		try {
			
		client = HttpClients.createDefault();
        String URL = "https://api.instaalerts.zone/SendSMS/sendmsg.php";
        
        //String URL = "https://dr-pod2-japi.instaalerts.zone/SendSMS/sendmsg.php";

	    HttpPost httpPost = new HttpPost(URL);
	 
	    List<NameValuePair> params = new ArrayList<NameValuePair>();
	    
	    String Username = "biacone";
        String Pwd = "Deoapps@123";
        String SenderName = "BIACOM";
        
        //Integer randomNumber =randomNumber;
	    
	    params.add(new BasicNameValuePair("uname", Username));
	    params.add(new BasicNameValuePair("pass", Pwd));
	    params.add(new BasicNameValuePair("send", SenderName));
	    params.add(new BasicNameValuePair("dest", mobile));
	    
	    
		//String message = "Welcome to BIAC. Your OTP is "+randomNumber+" . Please display at BIAC security gate. BIAC security reserve right to admission. Thank you.";
	    String message = "Hi, welcome to BIAC. Your OTP is "+randomNumber+" and please display at BIAC security Gate. Your OTP is valid up to "+ValidityDate+". Thank you.";
	    params.add(new BasicNameValuePair("msg", message));
	   // System.out.println(message);
	    httpPost.setEntity(new UrlEncodedFormEntity(params));
	    httpPost.setHeader("Content-type","application/x-www-form-urlencoded");
	 
	    CloseableHttpResponse response = client.execute(httpPost);
	    //System.out.println(response.getStatusLine().getStatusCode());
		}
		catch(Exception e) {
			System.out.println( e+ "exception");
			e.printStackTrace();
		}
		finally {
			try {
				if(client != null) {
					System.out.println( "ckeck client");
					client.close();
				}
			}catch(Exception e1) {
				System.out.println( e1+ "exception1");
				e1.printStackTrace();
			}
		}
		
		return 1;
	}
public int sendMessagenew(String mobile, int randomNumber,String ValidityDate) {
		
	CloseableHttpClient client = null;
	try {
		
	client = HttpClients.createDefault();
	String varvalues =  Integer.toString(randomNumber) + "|"+ ValidityDate +"|";
	
			//String URL="https://www.fast2sms.com/dev/bulkV2?authorization=kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6&route=dlt&sender_id=BIACOM&message=169135&variables_values= "+ URLEncoder.encode(varvalues,"UTF-8")+"&flash=0&numbers="+URLEncoder.encode(mobile,"UTF-8")+"";
	//String URL="https://www.fast2sms.com/dev/bulkV2?authorization=kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6&route=dlt&sender_id=BIACOM&message=169135&variables_values="+varvalues+"&flash=0&numbers="+mobile+"";
	//String URL = "https://www.fast2sms.com/dev/bulkV2?authorization=kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6&route=otp&variables_values='"+varvalues+"'&flash=0&numbers='"+mobile+"'";
   // String URL = "https://api.instaalerts.zone/SendSMS/sendmsg.php";
	//String URL = "https://www.fast2sms.com/dev/bulkV2?authorization=kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6&route=otp&variables_values="+varvalues+"&flash=0&numbers="+mobile+"";
    //String URL = "https://dr-pod2-japi.instaalerts.zone/SendSMS/sendmsg.php";
	//String URL = "https://www.fast2sms.com/dev/bulkV2...orization=<Your-API-Key>&route=dlt&sender_id=BIACOM&message=169137&variables_values="+varvalues+"&flash=0&numbers="+mobile+"";
			String URL="https://www.fast2sms.com/dev/bulkV2?authorization=kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6&route=dlt&sender_id=BIACOM&message=169135&variables_values="+randomNumber+"%7C"+ValidityDate+"%7C&flash=0&numbers="+mobile+"";
    HttpGet httpget = new HttpGet(URL);
 
    //List<NameValuePair> params = new ArrayList<NameValuePair>();
    
   // String Username = "kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6";
    //String Pwd = "Deoapps@123";
   // String SenderName = "BIACOM";
    //String varvalues =  Integer.toString(randomNumber);
    
    //Integer randomNumber =randomNumber;
    
   // params.add(new BasicNameValuePair("authorization", Username));
   // params.add(new BasicNameValuePair("route", "otp"));
    //params.add(new BasicNameValuePair("variables_values", varvalues));
    //params.add(new BasicNameValuePair("numbers", mobile));
    //params.add(new BasicNameValuePair("flash", "0"));
    
    
	//String message = "Welcome to BIAC. Your OTP is "+randomNumber+" . Please display at BIAC security gate. BIAC security reserve right to admission. Thank you.";
  // String message = "Hi, welcome to BIAC. Your OTP is "+randomNumber+" and please display at BIAC security Gate. Your OTP is valid up to "+ValidityDate+". Thank you.";
    //params.add(new BasicNameValuePair("msg", message));
   // System.out.println(message);
   // httpget.setParams(new UrlEncodedFormEntity(params));
   // httpget.setParams(params);
    //httpget.setHeader("Content-type","application/x-www-form-urlencoded");
 
    CloseableHttpResponse response = client.execute(httpget);
    //System.out.println(response.getStatusLine().getStatusCode());
	}
	catch(Exception e) {
		System.out.println( e+ "exception");
		e.printStackTrace();
	}
	finally {
		try {
			if(client != null) {
				System.out.println( "ckeck client");
				client.close();
			}
		}catch(Exception e1) {
			System.out.println( e1+ "exception1");
			e1.printStackTrace();
		}
	}
	
	return 1;
	}

public int sendCancelMessage(String mobile, String randomNumber) {
		
		CloseableHttpClient client = null;
		try {
		client = HttpClients.createDefault();
        String URL = "https://api.instaalerts.zone/SendSMS/sendmsg.php";

	    HttpPost httpPost = new HttpPost(URL);
	 
	    List<NameValuePair> params = new ArrayList<NameValuePair>();
	    
	    String Username = "biacone";
        String Pwd = "Deoapps@123";
        String SenderName = "BIACOM";
        
        //Integer randomNumber =randomNumber;
	    
	    params.add(new BasicNameValuePair("uname", Username));
	    params.add(new BasicNameValuePair("pass", Pwd));
	    params.add(new BasicNameValuePair("send", SenderName));
	    params.add(new BasicNameValuePair("dest", mobile));
	    
	    
		//String message = "Welcome to BIAC. Your OTP is "+randomNumber+" . Please display at BIAC security gate. BIAC security reserve right to admission. Thank you.";
	    String message = "Hi, your gate pass request with OTP "+randomNumber+" is cancelled. Please contact the concerned official for any further details. Thank you.BIAC Security team.";
	    params.add(new BasicNameValuePair("msg", message));
	    //System.out.println(message);
	    httpPost.setEntity(new UrlEncodedFormEntity(params));
	    httpPost.setHeader("Content-type","application/x-www-form-urlencoded");
	 
	    CloseableHttpResponse response = client.execute(httpPost);
	    //System.out.println(response.getStatusLine().getStatusCode());
		}catch(Exception e) {
			e.printStackTrace();
		}finally {
			try {
				if(client != null) {
					client.close();
				}
			}catch(Exception e1) {
				e1.printStackTrace();
			}
		}
		
		return 1;
	}
	

public int sendCancelMessagenew(String mobile, String randomNumber) {
	
	CloseableHttpClient client = null;
	try {
		
	client = HttpClients.createDefault();
	//String varvalues =  Integer.toString(randomNumber) + "|"+ ValidityDate +"|";
	
			//String URL="https://www.fast2sms.com/dev/bulkV2?authorization=kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6&route=dlt&sender_id=BIACOM&message=169135&variables_values= "+ URLEncoder.encode(varvalues,"UTF-8")+"&flash=0&numbers="+URLEncoder.encode(mobile,"UTF-8")+"";
	//String URL="https://www.fast2sms.com/dev/bulkV2?authorization=kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6&route=dlt&sender_id=BIACOM&message=169135&variables_values="+varvalues+"&flash=0&numbers="+mobile+"";
	//String URL = "https://www.fast2sms.com/dev/bulkV2?authorization=kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6&route=otp&variables_values='"+varvalues+"'&flash=0&numbers='"+mobile+"'";
   // String URL = "https://api.instaalerts.zone/SendSMS/sendmsg.php";
	//String URL = "https://www.fast2sms.com/dev/bulkV2?authorization=kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6&route=otp&variables_values="+varvalues+"&flash=0&numbers="+mobile+"";
    //String URL = "https://dr-pod2-japi.instaalerts.zone/SendSMS/sendmsg.php";
	//String URL = "https://www.fast2sms.com/dev/bulkV2...orization=<Your-API-Key>&route=dlt&sender_id=BIACOM&message=169137&variables_values="+varvalues+"&flash=0&numbers="+mobile+"";
			String URL="https://www.fast2sms.com/dev/bulkV2?authorization=kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6&route=dlt&sender_id=BIACOM&message=169134&variables_values="+randomNumber+"%7C&flash=0&numbers="+mobile+"";
    HttpGet httpget = new HttpGet(URL);
 
    //List<NameValuePair> params = new ArrayList<NameValuePair>();
    
   // String Username = "kElAYGLCHXyObZ90TqP4Ic8ouMspVtwi62nRzdWhS1Drme7U5ahqopUOazHAW8bSeZcwP5JiBju4MvG6";
    //String Pwd = "Deoapps@123";
   // String SenderName = "BIACOM";
    //String varvalues =  Integer.toString(randomNumber);
    
    //Integer randomNumber =randomNumber;
    
   // params.add(new BasicNameValuePair("authorization", Username));
   // params.add(new BasicNameValuePair("route", "otp"));
    //params.add(new BasicNameValuePair("variables_values", varvalues));
    //params.add(new BasicNameValuePair("numbers", mobile));
    //params.add(new BasicNameValuePair("flash", "0"));
    
    
	//String message = "Welcome to BIAC. Your OTP is "+randomNumber+" . Please display at BIAC security gate. BIAC security reserve right to admission. Thank you.";
  // String message = "Hi, welcome to BIAC. Your OTP is "+randomNumber+" and please display at BIAC security Gate. Your OTP is valid up to "+ValidityDate+". Thank you.";
    //params.add(new BasicNameValuePair("msg", message));
   // System.out.println(message);
   // httpget.setParams(new UrlEncodedFormEntity(params));
   // httpget.setParams(params);
    //httpget.setHeader("Content-type","application/x-www-form-urlencoded");
 
    CloseableHttpResponse response = client.execute(httpget);
    //System.out.println(response.getStatusLine().getStatusCode());
	}
	catch(Exception e) {
		System.out.println( e+ "exception");
		e.printStackTrace();
	}
	finally {
		try {
			if(client != null) {
				System.out.println( "ckeck client");
				client.close();
			}
		}catch(Exception e1) {
			System.out.println( e1+ "exception1");
			e1.printStackTrace();
		}
	}
	
	return 1;
}
}
	

	/*public static void main(String[] args) {
		
		SMSUtil util = new SMSUtil();
		// String msg = "Welcome to BIAC. Your OTP is 237332 . Please display at BIAC security gate. BIAC security reserve right to admission. Thank you.";
		// util.sendMessage("7337272123", msg);
		
		System.out.println(util.getRandomNumber());
	}*/
	
	

