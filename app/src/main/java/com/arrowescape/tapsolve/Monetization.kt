package com.arrowescape.tapsolve

import android.app.Activity
import android.os.SystemClock
import androidx.compose.runtime.*
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.*
import com.google.android.gms.ads.rewarded.*
import com.google.android.ump.UserMessagingPlatform
import com.android.billingclient.api.*

class Ads(private val activity:Activity){
 private var initialized=false; private var inter:InterstitialAd?=null;private var reward:RewardedAd?=null;private var showing=false;private var last=0L;private val times=mutableListOf<Long>()
 var ready by mutableStateOf(false);private set
 var privacyRequired by mutableStateOf(false);private set
 private val consent=UserMessagingPlatform.getConsentInformation(activity)
 fun start(){consent.requestConsentInfoUpdate(activity,com.google.android.ump.ConsentRequestParameters.Builder().build(),{UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity){initialize()};privacyRequired=consent.privacyOptionsRequirementStatus==com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED},{initialize()})}
 fun privacy(){UserMessagingPlatform.showPrivacyOptionsForm(activity){inter=null;reward=null;ready=false;initialize()}}
 private fun initialize(){if(!consent.canRequestAds())return;if(!initialized){initialized=true;MobileAds.initialize(activity){activity.runOnUiThread{load()}}}else load()}
 private fun load(){if(!consent.canRequestAds()||activity.isFinishing)return
 val interId=if(BuildConfig.DEBUG)"ca-app-pub-3940256099942544/1033173712" else BuildConfig.INTERSTITIAL_ID
 val rewardId=if(BuildConfig.DEBUG)"ca-app-pub-3940256099942544/5224354917" else BuildConfig.REWARDED_ID
 InterstitialAd.load(activity,interId,AdRequest.Builder().build(),object:InterstitialAdLoadCallback(){override fun onAdLoaded(a:InterstitialAd){inter=a}})
 RewardedAd.load(activity,rewardId,AdRequest.Builder().build(),object:RewardedAdLoadCallback(){override fun onAdLoaded(a:RewardedAd){reward=a;ready=true}})
 }
 fun video(onEarn:()->Unit,onDone:()->Unit={}){val a=reward;if(a==null||showing||!consent.canRequestAds()){onDone();return};reward=null;ready=false;showing=true;var earned=false;a.fullScreenContentCallback=object:FullScreenContentCallback(){override fun onAdDismissedFullScreenContent(){finish()};override fun onAdFailedToShowFullScreenContent(e:AdError){finish()};private fun finish(){showing=false;last=SystemClock.elapsedRealtime();load();onDone()}};a.show(activity){if(!earned){earned=true;onEarn()}}}
 fun transition(wins:Int,premium:Boolean,done:()->Unit){val now=SystemClock.elapsedRealtime();times.removeAll{now-it>3600000};val a=inter;if(premium||wins<9||(wins-5)%4!=0||now-last<180000||times.size>=6||a==null||showing||!consent.canRequestAds()){done();return};inter=null;showing=true;a.fullScreenContentCallback=object:FullScreenContentCallback(){override fun onAdShowedFullScreenContent(){last=now;times.add(now)};override fun onAdDismissedFullScreenContent(){finish()};override fun onAdFailedToShowFullScreenContent(e:AdError){finish()};private fun finish(){showing=false;load();done()}};a.show(activity)}
}
class Premium(private val activity:Activity,private val update:(Boolean)->Unit){
 var price by mutableStateOf<String?>(null);private set
 var message by mutableStateOf("");private set
 private var product:ProductDetails?=null
 private val client=BillingClient.newBuilder(activity).setListener{result,purchases->if(result.responseCode==BillingClient.BillingResponseCode.OK){purchases.orEmpty().forEach{grant(it)}}else message=result.debugMessage}.enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()).build()
 fun connect(){client.startConnection(object:BillingClientStateListener{override fun onBillingServiceDisconnected(){message="Billing disconnected"};override fun onBillingSetupFinished(r:BillingResult){if(r.responseCode==BillingClient.BillingResponseCode.OK){restore();val p=QueryProductDetailsParams.Product.newBuilder().setProductId("premium_upgrade").setProductType(BillingClient.ProductType.INAPP).build();client.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(listOf(p)).build()){result,details->activity.runOnUiThread{if(result.responseCode==BillingClient.BillingResponseCode.OK){product=details.productDetailsList.firstOrNull();price=product?.oneTimePurchaseOfferDetailsList?.firstOrNull()?.formattedPrice}}}}}})}
 private fun grant(p:Purchase){if("premium_upgrade" !in p.products||p.purchaseState!=Purchase.PurchaseState.PURCHASED)return;if(p.isAcknowledged){activity.runOnUiThread{update(true)}}else client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()){r->if(r.responseCode==BillingClient.BillingResponseCode.OK)activity.runOnUiThread{update(true)}}}
 fun restore(){if(!client.isReady)return;client.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()){r,ps->if(r.responseCode==BillingClient.BillingResponseCode.OK){val owned=ps.filter{"premium_upgrade" in it.products&&it.purchaseState==Purchase.PurchaseState.PURCHASED};if(owned.isEmpty())activity.runOnUiThread{update(false)} else owned.forEach{grant(it)}}}}
 fun buy(){val p=product?:return;val b=BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(p);p.oneTimePurchaseOfferDetailsList?.firstOrNull()?.offerToken?.let{b.setOfferToken(it)};val r=client.launchBillingFlow(activity,BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(b.build())).build());if(r.responseCode!=BillingClient.BillingResponseCode.OK)message=r.debugMessage}
 fun close(){client.endConnection()}
}
