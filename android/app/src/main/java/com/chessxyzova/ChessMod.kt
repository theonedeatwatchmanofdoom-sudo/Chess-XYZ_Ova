package com.chessxyzova

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class ModPiece(val name:String,val symbol:Char,val icon:String,val movement:String,val uncapturable:Boolean=false,val ruleDescription:String="")
data class ChessMod(val id:String,val name:String,val description:String,val startingFen:String,val allKings:Boolean=false,val noCheck:Boolean=false,val pieces:List<ModPiece> = emptyList()) {
    fun toJson()=JSONObject().apply {
        put("id",id);put("name",name);put("description",description);put("startingFen",startingFen);put("allKings",allKings);put("noCheck",noCheck)
        put("pieces",JSONArray().apply { pieces.forEach { p -> put(JSONObject().apply { put("name",p.name);put("symbol",p.symbol.toString());put("icon",p.icon);put("movement",p.movement);put("uncapturable",p.uncapturable);put("ruleDescription",p.ruleDescription) }) } })
    }
    companion object {
        fun fromJson(j:JSONObject):ChessMod {
            val ps=mutableListOf<ModPiece>();val a=j.optJSONArray("pieces")?:JSONArray()
            for(i in 0 until a.length()){val p=a.optJSONObject(i)?:continue;ps.add(ModPiece(p.optString("name","Custom piece"),p.optString("symbol","A").first(),p.optString("icon","✦"),p.optString("movement","KNIGHT_JUMP"),p.optBoolean("uncapturable"),p.optString("ruleDescription","")))}
            return ChessMod(j.optString("id"),j.optString("name","Untitled mod"),j.optString("description"),j.optString("startingFen",ChessGame().fen()),j.optBoolean("allKings"),j.optBoolean("noCheck"),ps)
        }
    }
}
class ChessModStore(private val prefs:SharedPreferences) {
    fun load():List<ChessMod> { val out=mutableListOf<ChessMod>();try{val a=JSONArray(prefs.getString("custom_mods_v1","[]")?:"[]");for(i in 0 until a.length())out.add(ChessMod.fromJson(a.getJSONObject(i)))}catch(_:Exception){};return out }
    fun save(mods:List<ChessMod>){val a=JSONArray();mods.forEach{a.put(it.toJson())};prefs.edit().putString("custom_mods_v1",a.toString()).apply()}
    fun builtIns():List<ChessMod>{val fen=ChessGame().fen();return listOf(
        ChessMod("classic","Classic Chess","Standard chess rules.",fen),
        ChessMod("all-kings","All Kings","Every piece moves one square in any direction. Check and checkmate are disabled.",fen,allKings=true),
        ChessMod("no-check","No Check","Play without check restrictions or checkmate.",fen,noCheck=true),
        ChessMod("royal-army","Royal Army","A starter army with three custom fairy pieces.",fen,pieces=listOf(ModPiece("Amazon",'A',"♕","AMAZON"),ModPiece("Archbishop",'C',"⛪","ARCHBISHOP"),ModPiece("Chancellor",'H',"♜","CHANCELLOR")))
    )}
}
