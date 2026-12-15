package com.biac.vehicle.util;

import java.util.ArrayList;
import java.util.List;

import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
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
	
	public int sendMessage(String mobile, int randomNumber) {
		
		CloseableHttpClient client = null;
		try {
		client = HttpClients.createDefault();
        String URL = "http://mgage.solutions/SendSMS/sendmsg.php";

	    HttpPost httpPost = new HttpPost(URL);
	 
	    List<NameValuePair> params = new ArrayList<NameValuePair>();
	    
	    String Username = "biacone";
        String Pwd = "e!5Lt!5R";
        String SenderName = "BIACOM";
        
        //Integer randomNumber =randomNumber;
	    
	    params.add(new BasicNameValuePair("uname", Username));
	    params.add(new BasicNameValuePair("pass", Pwd));
	    params.add(new BasicNameValuePair("send", SenderName));
	    params.add(new BasicNameValuePair("dest", mobile));
	    
	    
		String message = "Welcome to BIAC. Your OTP is "+randomNumber+" . Please display at BIAC security gate. BIAC security reserve right to admission. Thank you.";

	    params.add(new BasicNameValuePair("msg", message));
	    
	    httpPost.setEntity(new UrlEncodedFormEntity(params));
	    httpPost.setHeader("Content-type","application/x-www-form-urlencoded");
	 
	    CloseableHttpResponse response = client.execute(httpPost);
	    System.out.println(response.getStatusLine().getStatusCode());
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

	
	}
	
	/*public static void main(String[] args) {
		
		SMSUtil util = new SMSUtil();
		// String msg = "Welcome to BIAC. Your OTP is 237332 . Please display at BIAC security gate. BIAC security reserve right to admission. Thank you.";
		// util.sendMessage("7337272123", msg);
		
		System.out.println(util.getRandomNumber());
	}*/
	
	

