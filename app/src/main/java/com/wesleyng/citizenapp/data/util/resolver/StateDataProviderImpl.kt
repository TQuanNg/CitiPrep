package com.wesleyng.citizenapp.data.util.resolver

import android.content.Context
import com.wesleyng.citizenapp.data.model.remote.StateInfo
import com.wesleyng.citizenapp.data.repository.StateDataRepository
import com.wesleyng.citizenapp.data.util.parser.GsonJsonParser
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Implementation of StateDataProvider
 * Fetches state data from network (GitHub) with local fallback
 * Uses simplified zipcode to state mapping
 */
@Singleton
class StateDataProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val jsonParser: GsonJsonParser,
    private val stateDataRepository: StateDataRepository
) : StateDataProvider {

    private var statesData: Map<String, StateInfo>? = null
    private var nationalData: StateInfo? = null
    private val mutex = Mutex() // For thread-safe data loading

    // ...existing code...

    /**
     * Load state data from repository (network with local fallback)
     */
    private suspend fun loadStateData(): Map<String, StateInfo> {
        val responseResult = stateDataRepository.getStateDataResponse()

        val response = responseResult.getOrElse { exception ->
            // If repository fails, try local fallback as last resort
            try {
                val json = context.assets.open("dynamic_question_answers.json")
                    .bufferedReader()
                    .use { it.readText() }
                jsonParser.parseStateDataResponse(json)
            } catch (e: Exception) {
                throw e // Throw instead of returning empty map
            }
        }

        // Store national data
        try {
            nationalData = StateInfo(
                name = "United States",
                abbreviation = "US",
                capital = "Washington, D.C.",
                governor = "",
                senators = emptyList(),
                chiefJustice = response.chiefJustice.takeIf { it.isNotEmpty() } ?: "John G. Roberts Jr.",
                representative = null,
                president = response.president?.takeIf { it.isNotEmpty() },
                vicePresident = response.vicePresident?.takeIf { it.isNotEmpty() },
                speaker = response.speaker?.takeIf { it.isNotEmpty() }
            )
        } catch (e: Exception) {
            // Handle error silently
        }

        val stateDataList = response.states

        val statesMap = try {
            stateDataList.associate { stateData ->
                stateData.stateAbbr to StateInfo(
                    name = stateData.state,
                    abbreviation = stateData.stateAbbr,
                    capital = stateData.capital,
                    governor = stateData.governor,
                    senators = stateData.senators?.map { it.name } ?: emptyList(),
                    chiefJustice = response.chiefJustice.takeIf { it.isNotEmpty() } ?: "John G. Roberts Jr.",
                    representative = null,
                    president = response.president?.takeIf { it.isNotEmpty() },
                    vicePresident = response.vicePresident?.takeIf { it.isNotEmpty() },
                    speaker = response.speaker?.takeIf { it.isNotEmpty() }
                )
            }
        } catch (e: Exception) {
            emptyMap()
        }

        return statesMap
    }

    // Zipcode to state abbreviation mapping
    private val zipcodeToStateMap = mapOf(
        "350" to "AL", "351" to "AL", "352" to "AL", "354" to "AL", "355" to "AL",
        "356" to "AL", "357" to "AL", "358" to "AL", "359" to "AL", "360" to "AL",
        "361" to "AL", "362" to "AL", "363" to "AL", "364" to "AL", "365" to "AL",
        "366" to "AL", "367" to "AL", "368" to "AL", "369" to "AL",
        "995" to "AK", "996" to "AK", "997" to "AK", "998" to "AK", "999" to "AK",
        "850" to "AZ", "851" to "AZ", "852" to "AZ", "853" to "AZ", "855" to "AZ",
        "856" to "AZ", "857" to "AZ", "859" to "AZ", "860" to "AZ", "863" to "AZ",
        "864" to "AZ", "865" to "AZ",
        "716" to "AR", "717" to "AR", "718" to "AR", "719" to "AR", "720" to "AR",
        "721" to "AR", "722" to "AR", "723" to "AR", "724" to "AR", "725" to "AR",
        "726" to "AR", "727" to "AR", "728" to "AR", "729" to "AR",
        "900" to "CA", "901" to "CA", "902" to "CA", "903" to "CA", "904" to "CA",
        "905" to "CA", "906" to "CA", "907" to "CA", "908" to "CA", "910" to "CA",
        "911" to "CA", "912" to "CA", "913" to "CA", "914" to "CA", "915" to "CA",
        "916" to "CA", "917" to "CA", "918" to "CA", "919" to "CA", "920" to "CA",
        "921" to "CA", "922" to "CA", "923" to "CA", "924" to "CA", "925" to "CA",
        "926" to "CA", "927" to "CA", "928" to "CA", "930" to "CA", "931" to "CA",
        "932" to "CA", "933" to "CA", "934" to "CA", "935" to "CA", "936" to "CA",
        "937" to "CA", "938" to "CA", "939" to "CA", "940" to "CA", "941" to "CA",
        "942" to "CA", "943" to "CA", "944" to "CA", "945" to "CA", "946" to "CA",
        "947" to "CA", "948" to "CA", "949" to "CA", "950" to "CA", "951" to "CA",
        "952" to "CA", "953" to "CA", "954" to "CA", "955" to "CA", "956" to "CA",
        "957" to "CA", "958" to "CA", "959" to "CA", "960" to "CA", "961" to "CA",
        "800" to "CO", "801" to "CO", "802" to "CO", "803" to "CO", "804" to "CO",
        "805" to "CO", "806" to "CO", "807" to "CO", "808" to "CO", "809" to "CO",
        "810" to "CO", "811" to "CO", "812" to "CO", "813" to "CO", "814" to "CO",
        "815" to "CO", "816" to "CO",
        "060" to "CT", "061" to "CT", "062" to "CT", "063" to "CT", "064" to "CT",
        "065" to "CT", "066" to "CT", "067" to "CT", "068" to "CT", "069" to "CT",
        "197" to "DE", "198" to "DE", "199" to "DE",
        "200" to "DC", "201" to "DC", "202" to "DC", "203" to "DC", "204" to "DC", "205" to "DC",
        "320" to "FL", "321" to "FL", "322" to "FL", "323" to "FL", "324" to "FL",
        "325" to "FL", "326" to "FL", "327" to "FL", "328" to "FL", "329" to "FL",
        "330" to "FL", "331" to "FL", "332" to "FL", "333" to "FL", "334" to "FL",
        "335" to "FL", "336" to "FL", "337" to "FL", "338" to "FL", "339" to "FL",
        "340" to "FL", "341" to "FL", "342" to "FL", "344" to "FL", "346" to "FL",
        "347" to "FL",
        "300" to "GA", "301" to "GA", "302" to "GA", "303" to "GA", "304" to "GA",
        "305" to "GA", "306" to "GA", "307" to "GA", "308" to "GA", "309" to "GA",
        "310" to "GA", "311" to "GA", "312" to "GA", "313" to "GA", "314" to "GA",
        "315" to "GA", "316" to "GA", "317" to "GA", "318" to "GA", "319" to "GA",
        "967" to "HI", "968" to "HI",
        "832" to "ID", "833" to "ID", "834" to "ID", "835" to "ID", "836" to "ID", "837" to "ID", "838" to "ID",
        "600" to "IL", "601" to "IL", "602" to "IL", "603" to "IL", "604" to "IL",
        "605" to "IL", "606" to "IL", "607" to "IL", "608" to "IL", "609" to "IL",
        "610" to "IL", "611" to "IL", "612" to "IL", "613" to "IL", "614" to "IL",
        "615" to "IL", "616" to "IL", "617" to "IL", "618" to "IL", "619" to "IL",
        "620" to "IL", "622" to "IL", "623" to "IL", "624" to "IL", "625" to "IL",
        "626" to "IL", "627" to "IL", "628" to "IL", "629" to "IL",
        "460" to "IN", "461" to "IN", "462" to "IN", "463" to "IN", "464" to "IN",
        "465" to "IN", "466" to "IN", "467" to "IN", "468" to "IN", "469" to "IN",
        "470" to "IN", "471" to "IN", "472" to "IN", "473" to "IN", "474" to "IN",
        "475" to "IN", "476" to "IN", "477" to "IN", "478" to "IN", "479" to "IN",
        "500" to "IA", "501" to "IA", "502" to "IA", "503" to "IA", "504" to "IA",
        "505" to "IA", "506" to "IA", "507" to "IA", "508" to "IA", "509" to "IA",
        "510" to "IA", "511" to "IA", "512" to "IA", "513" to "IA", "514" to "IA",
        "515" to "IA", "516" to "IA", "520" to "IA", "521" to "IA", "522" to "IA",
        "523" to "IA", "524" to "IA", "525" to "IA", "526" to "IA", "527" to "IA", "528" to "IA",
        "660" to "KS", "664" to "KS", "665" to "KS", "666" to "KS", "667" to "KS",
        "668" to "KS", "669" to "KS", "670" to "KS", "671" to "KS", "672" to "KS",
        "673" to "KS", "674" to "KS", "675" to "KS", "676" to "KS", "677" to "KS",
        "678" to "KS", "679" to "KS",
        "400" to "KY", "401" to "KY", "402" to "KY", "403" to "KY", "404" to "KY",
        "405" to "KY", "406" to "KY", "407" to "KY", "408" to "KY", "409" to "KY",
        "410" to "KY", "411" to "KY", "412" to "KY", "413" to "KY", "414" to "KY",
        "415" to "KY", "416" to "KY", "417" to "KY", "418" to "KY", "420" to "KY",
        "421" to "KY", "422" to "KY", "423" to "KY", "424" to "KY", "425" to "KY",
        "426" to "KY", "427" to "KY",
        "700" to "LA", "701" to "LA", "703" to "LA", "704" to "LA", "705" to "LA",
        "706" to "LA", "707" to "LA", "708" to "LA", "710" to "LA", "711" to "LA",
        "712" to "LA", "713" to "LA", "714" to "LA",
        "039" to "ME", "040" to "ME", "041" to "ME", "042" to "ME", "043" to "ME",
        "044" to "ME", "045" to "ME", "046" to "ME", "047" to "ME", "048" to "ME", "049" to "ME",
        "206" to "MD", "207" to "MD", "208" to "MD", "209" to "MD", "210" to "MD",
        "211" to "MD", "212" to "MD", "214" to "MD", "215" to "MD", "216" to "MD",
        "217" to "MD", "218" to "MD", "219" to "MD",
        "010" to "MA", "011" to "MA", "012" to "MA", "013" to "MA", "014" to "MA",
        "015" to "MA", "016" to "MA", "017" to "MA", "018" to "MA", "019" to "MA",
        "020" to "MA", "021" to "MA", "022" to "MA", "023" to "MA", "024" to "MA",
        "025" to "MA", "026" to "MA", "027" to "MA",
        "480" to "MI", "481" to "MI", "482" to "MI", "483" to "MI", "484" to "MI",
        "485" to "MI", "486" to "MI", "487" to "MI", "488" to "MI", "489" to "MI",
        "490" to "MI", "491" to "MI", "492" to "MI", "493" to "MI", "494" to "MI",
        "495" to "MI", "496" to "MI", "497" to "MI", "498" to "MI", "499" to "MI",
        "550" to "MN", "551" to "MN", "553" to "MN", "554" to "MN", "555" to "MN",
        "556" to "MN", "557" to "MN", "558" to "MN", "559" to "MN", "560" to "MN",
        "561" to "MN", "562" to "MN", "563" to "MN", "564" to "MN", "565" to "MN",
        "566" to "MN", "567" to "MN",
        "386" to "MS", "387" to "MS", "388" to "MS", "389" to "MS", "390" to "MS",
        "391" to "MS", "392" to "MS", "393" to "MS", "394" to "MS", "395" to "MS",
        "396" to "MS", "397" to "MS",
        "630" to "MO", "631" to "MO", "633" to "MO", "634" to "MO", "635" to "MO",
        "636" to "MO", "637" to "MO", "638" to "MO", "639" to "MO", "640" to "MO",
        "641" to "MO", "644" to "MO", "645" to "MO", "646" to "MO", "647" to "MO",
        "648" to "MO", "649" to "MO", "650" to "MO", "651" to "MO", "652" to "MO",
        "653" to "MO", "654" to "MO", "655" to "MO", "656" to "MO", "657" to "MO", "658" to "MO",
        "590" to "MT", "591" to "MT", "592" to "MT", "593" to "MT", "594" to "MT",
        "595" to "MT", "596" to "MT", "597" to "MT", "598" to "MT", "599" to "MT",
        "680" to "NE", "681" to "NE", "683" to "NE", "684" to "NE", "685" to "NE",
        "686" to "NE", "687" to "NE", "688" to "NE", "689" to "NE", "690" to "NE", "691" to "NE", "693" to "NE",
        "889" to "NV", "890" to "NV", "891" to "NV", "893" to "NV", "894" to "NV", "895" to "NV",
        "897" to "NV", "898" to "NV",
        "030" to "NH", "031" to "NH", "032" to "NH", "033" to "NH", "034" to "NH",
        "035" to "NH", "036" to "NH", "037" to "NH", "038" to "NH",
        "070" to "NJ", "071" to "NJ", "072" to "NJ", "073" to "NJ", "074" to "NJ",
        "075" to "NJ", "076" to "NJ", "077" to "NJ", "078" to "NJ", "079" to "NJ",
        "080" to "NJ", "081" to "NJ", "082" to "NJ", "083" to "NJ", "084" to "NJ",
        "085" to "NJ", "086" to "NJ", "087" to "NJ", "088" to "NJ", "089" to "NJ",
        "870" to "NM", "871" to "NM", "872" to "NM", "873" to "NM", "874" to "NM",
        "875" to "NM", "877" to "NM", "878" to "NM", "879" to "NM", "880" to "NM",
        "881" to "NM", "882" to "NM", "883" to "NM", "884" to "NM",
        "100" to "NY", "101" to "NY", "102" to "NY", "103" to "NY", "104" to "NY",
        "105" to "NY", "106" to "NY", "107" to "NY", "108" to "NY", "109" to "NY",
        "110" to "NY", "111" to "NY", "112" to "NY", "113" to "NY", "114" to "NY",
        "115" to "NY", "116" to "NY", "117" to "NY", "118" to "NY", "119" to "NY",
        "120" to "NY", "121" to "NY", "122" to "NY", "123" to "NY", "124" to "NY",
        "125" to "NY", "126" to "NY", "127" to "NY", "128" to "NY", "129" to "NY",
        "130" to "NY", "131" to "NY", "132" to "NY", "133" to "NY", "134" to "NY",
        "135" to "NY", "136" to "NY", "137" to "NY", "138" to "NY", "139" to "NY",
        "140" to "NY", "141" to "NY", "142" to "NY", "143" to "NY", "144" to "NY",
        "145" to "NY", "146" to "NY", "147" to "NY", "148" to "NY", "149" to "NY",
        "270" to "NC", "271" to "NC", "272" to "NC", "273" to "NC", "274" to "NC",
        "275" to "NC", "276" to "NC", "277" to "NC", "278" to "NC", "279" to "NC",
        "280" to "NC", "281" to "NC", "282" to "NC", "283" to "NC", "284" to "NC",
        "285" to "NC", "286" to "NC", "287" to "NC", "288" to "NC", "289" to "NC",
        "580" to "ND", "581" to "ND", "582" to "ND", "583" to "ND", "584" to "ND",
        "585" to "ND", "586" to "ND", "587" to "ND", "588" to "ND",
        "430" to "OH", "431" to "OH", "432" to "OH", "433" to "OH", "434" to "OH",
        "435" to "OH", "436" to "OH", "437" to "OH", "438" to "OH", "439" to "OH",
        "440" to "OH", "441" to "OH", "442" to "OH", "443" to "OH", "444" to "OH",
        "445" to "OH", "446" to "OH", "447" to "OH", "448" to "OH", "449" to "OH",
        "450" to "OH", "451" to "OH", "452" to "OH", "453" to "OH", "454" to "OH",
        "455" to "OH", "456" to "OH", "457" to "OH", "458" to "OH",
        "730" to "OK", "731" to "OK", "734" to "OK", "735" to "OK", "736" to "OK",
        "737" to "OK", "738" to "OK", "739" to "OK", "740" to "OK", "741" to "OK",
        "743" to "OK", "744" to "OK", "745" to "OK", "746" to "OK", "747" to "OK",
        "748" to "OK", "749" to "OK",
        "970" to "OR", "971" to "OR", "972" to "OR", "973" to "OR", "974" to "OR",
        "975" to "OR", "976" to "OR", "977" to "OR", "978" to "OR", "979" to "OR",
        "150" to "PA", "151" to "PA", "152" to "PA", "153" to "PA", "154" to "PA",
        "155" to "PA", "156" to "PA", "157" to "PA", "158" to "PA", "159" to "PA",
        "160" to "PA", "161" to "PA", "162" to "PA", "163" to "PA", "164" to "PA",
        "165" to "PA", "166" to "PA", "167" to "PA", "168" to "PA", "169" to "PA",
        "170" to "PA", "171" to "PA", "172" to "PA", "173" to "PA", "174" to "PA",
        "175" to "PA", "176" to "PA", "177" to "PA", "178" to "PA", "179" to "PA",
        "180" to "PA", "181" to "PA", "182" to "PA", "183" to "PA", "184" to "PA",
        "185" to "PA", "186" to "PA", "187" to "PA", "188" to "PA", "189" to "PA",
        "190" to "PA", "191" to "PA", "192" to "PA", "193" to "PA", "194" to "PA", "195" to "PA", "196" to "PA",
        "028" to "RI", "029" to "RI",
        "290" to "SC", "291" to "SC", "292" to "SC", "293" to "SC", "294" to "SC",
        "295" to "SC", "296" to "SC", "297" to "SC", "298" to "SC", "299" to "SC",
        "570" to "SD", "571" to "SD", "572" to "SD", "573" to "SD", "574" to "SD",
        "575" to "SD", "576" to "SD", "577" to "SD",
        "370" to "TN", "371" to "TN", "372" to "TN", "373" to "TN", "374" to "TN",
        "375" to "TN", "376" to "TN", "377" to "TN", "378" to "TN", "379" to "TN",
        "380" to "TN", "381" to "TN", "382" to "TN", "383" to "TN", "384" to "TN", "385" to "TN",
        "750" to "TX", "751" to "TX", "752" to "TX", "753" to "TX", "754" to "TX",
        "755" to "TX", "756" to "TX", "757" to "TX", "758" to "TX", "759" to "TX",
        "760" to "TX", "761" to "TX", "762" to "TX", "763" to "TX", "764" to "TX",
        "765" to "TX", "766" to "TX", "767" to "TX", "768" to "TX", "769" to "TX",
        "770" to "TX", "771" to "TX", "772" to "TX", "773" to "TX", "774" to "TX",
        "775" to "TX", "776" to "TX", "777" to "TX", "778" to "TX", "779" to "TX",
        "780" to "TX", "781" to "TX", "782" to "TX", "783" to "TX", "784" to "TX",
        "785" to "TX", "786" to "TX", "787" to "TX", "788" to "TX", "789" to "TX",
        "790" to "TX", "791" to "TX", "792" to "TX", "793" to "TX", "794" to "TX",
        "795" to "TX", "796" to "TX", "797" to "TX", "798" to "TX", "799" to "TX",
        "840" to "UT", "841" to "UT", "842" to "UT", "843" to "UT", "844" to "UT",
        "845" to "UT", "846" to "UT", "847" to "UT",
        "050" to "VT", "051" to "VT", "052" to "VT", "053" to "VT", "054" to "VT",
        "056" to "VT", "057" to "VT", "058" to "VT", "059" to "VT",
        "220" to "VA", "221" to "VA", "222" to "VA", "223" to "VA", "224" to "VA",
        "225" to "VA", "226" to "VA", "227" to "VA", "228" to "VA", "229" to "VA",
        "230" to "VA", "231" to "VA", "232" to "VA", "233" to "VA", "234" to "VA",
        "235" to "VA", "236" to "VA", "237" to "VA", "238" to "VA", "239" to "VA",
        "240" to "VA", "241" to "VA", "242" to "VA", "243" to "VA", "244" to "VA",
        "245" to "VA", "246" to "VA",
        "980" to "WA", "981" to "WA", "982" to "WA", "983" to "WA", "984" to "WA",
        "985" to "WA", "986" to "WA", "988" to "WA", "989" to "WA", "990" to "WA",
        "991" to "WA", "992" to "WA", "993" to "WA", "994" to "WA",
        "247" to "WV", "248" to "WV", "249" to "WV", "250" to "WV", "251" to "WV",
        "252" to "WV", "253" to "WV", "254" to "WV", "255" to "WV", "256" to "WV",
        "257" to "WV", "258" to "WV", "259" to "WV", "260" to "WV", "261" to "WV",
        "262" to "WV", "263" to "WV", "264" to "WV", "265" to "WV", "266" to "WV", "267" to "WV", "268" to "WV",
        "530" to "WI", "531" to "WI", "532" to "WI", "534" to "WI", "535" to "WI",
        "537" to "WI", "538" to "WI", "539" to "WI", "540" to "WI", "541" to "WI",
        "542" to "WI", "543" to "WI", "544" to "WI", "545" to "WI", "546" to "WI",
        "547" to "WI", "548" to "WI", "549" to "WI",
        "825" to "WY", "826" to "WY", "827" to "WY", "828" to "WY", "829" to "WY", "831" to "WY"
    )

    /**
     * Get cached state data or load it (thread-safe)
     */
    private suspend fun getStatesData(): Map<String, StateInfo> {
        return statesData ?: mutex.withLock {
            statesData ?: loadStateData().also { statesData = it }
        }
    }

    override suspend fun getAllStates(): List<StateInfo> {
        return getStatesData().values.toList()
    }

    override suspend fun getStateByZipcode(zipcode: String): StateInfo? = withContext(Dispatchers.IO) {
        if (zipcode.length < 3) {
            return@withContext null
        }

        val prefix = zipcode.take(3)
        val stateAbbr = zipcodeToStateMap[prefix]
        val statesData = getStatesData()
        val result = statesData[stateAbbr]

        result
    }

    /**
     * Refresh state data from network
     */
    suspend fun refreshStateData() {
        mutex.withLock {
            statesData = loadStateData()
        }
    }

    override suspend fun getPresident(): String {
        return try {
            ensureDataLoaded()
            nationalData?.president ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    override suspend fun getVicePresident(): String {
        return try {
            ensureDataLoaded()
            nationalData?.vicePresident ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    override suspend fun getSpeaker(): String {
        return try {
            ensureDataLoaded()
            nationalData?.speaker ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    override suspend fun getChiefJustice(): String {
        return try {
            ensureDataLoaded()
            nationalData?.chiefJustice ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Ensure data is loaded before accessing it
     */
    private suspend fun ensureDataLoaded() {
        if (statesData == null) {
            getStatesData()
        }
    }
}

