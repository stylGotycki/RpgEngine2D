<?xml version="1.0" encoding="UTF-8"?>
<tileset version="1.10"
         tiledversion="1.11.2"
         name="dungeon-basic"
         tilewidth="16"
         tileheight="16"
         tilecount="80"
         columns="16">

 <properties>
  <property name="theme" value="dungeon"/>
 </properties>

 <image source="dungeon-basic.png" width="256" height="80"/>

  <tile id="0">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,north"/>
    <property name="tileId" value="wall.n"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="1">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,east"/>
    <property name="tileId" value="wall.e"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="2">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,south"/>
    <property name="tileId" value="wall.s"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="3">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,west"/>
    <property name="tileId" value="wall.w"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="4">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,north,light,torch"/>
    <property name="tileId" value="wall.torch_n"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.15"/>
   </properties>
  </tile>

  <tile id="5">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,east,light,torch"/>
    <property name="tileId" value="wall.torch_e"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.15"/>
   </properties>
  </tile>

  <tile id="6">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,south,light,torch"/>
    <property name="tileId" value="wall.torch_s"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.15"/>
   </properties>
  </tile>

  <tile id="7">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,west,light,torch"/>
    <property name="tileId" value="wall.torch_w"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.15"/>
   </properties>
  </tile>

  <tile id="8">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,corner,outer,nw"/>
    <property name="tileId" value="wall.corner_nw"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="9">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,corner,outer,ne"/>
    <property name="tileId" value="wall.corner_ne"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="10">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,corner,outer,se"/>
    <property name="tileId" value="wall.corner_se"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="11">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,corner,outer,sw"/>
    <property name="tileId" value="wall.corner_sw"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="12">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,corner,inner,nw"/>
    <property name="tileId" value="wall.inner_nw"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="13">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,corner,inner,ne"/>
    <property name="tileId" value="wall.inner_ne"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="14">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,corner,inner,se"/>
    <property name="tileId" value="wall.inner_se"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="15">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,corner,inner,sw"/>
    <property name="tileId" value="wall.inner_sw"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="1"/>
   </properties>
  </tile>

  <tile id="16">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="tags" value="ground,dungeon,stone"/>
    <property name="tileId" value="floor.stone"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="4"/>
   </properties>
  </tile>

  <tile id="17">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="tags" value="ground,dungeon,stone,moss"/>
    <property name="tileId" value="floor.mossy"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.6"/>
   </properties>
  </tile>

  <tile id="18">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="tags" value="ground,dungeon,stone,cracked"/>
    <property name="tileId" value="floor.cracked"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.35"/>
   </properties>
  </tile>

  <tile id="19">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="tags" value="ground,dungeon,grate,metal,bridge"/>
    <property name="tileId" value="floor.grate"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="20">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,hole,obstacle"/>
    <property name="tileId" value="pit.hole"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.2"/>
   </properties>
  </tile>

  <tile id="21">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,hole,grate,obstacle"/>
    <property name="tileId" value="pit.hole_grate"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="22">
   <properties>
    <property name="damage" type="int" value="1"/>
    <property name="generationLayer" value="details"/>
    <property name="role" value="HAZARD"/>
    <property name="tags" value="detail,hazard,trap,spikes"/>
    <property name="tileId" value="hazard.spikes"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.25"/>
   </properties>
  </tile>

  <tile id="23">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="WALL"/>
    <property name="tags" value="boundary,wall,dungeon,stone,solid"/>
    <property name="tileId" value="wall.fill"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.5"/>
   </properties>
  </tile>

  <tile id="24">
   <properties>
    <property name="blocksSight" type="bool" value="false"/>
    <property name="facing" value="N"/>
    <property name="generationLayer" value="ground"/>
    <property name="open" type="bool" value="true"/>
    <property name="role" value="DOOR"/>
    <property name="tags" value="boundary,door,connector,open,north"/>
    <property name="tileId" value="door.open_n"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.12"/>
   </properties>
  </tile>

  <tile id="25">
   <properties>
    <property name="blocksSight" type="bool" value="false"/>
    <property name="facing" value="E"/>
    <property name="generationLayer" value="ground"/>
    <property name="open" type="bool" value="true"/>
    <property name="role" value="DOOR"/>
    <property name="tags" value="boundary,door,connector,open,east"/>
    <property name="tileId" value="door.open_e"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.12"/>
   </properties>
  </tile>

  <tile id="26">
   <properties>
    <property name="blocksSight" type="bool" value="false"/>
    <property name="facing" value="S"/>
    <property name="generationLayer" value="ground"/>
    <property name="open" type="bool" value="true"/>
    <property name="role" value="DOOR"/>
    <property name="tags" value="boundary,door,connector,open,south"/>
    <property name="tileId" value="door.open_s"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.12"/>
   </properties>
  </tile>

  <tile id="27">
   <properties>
    <property name="blocksSight" type="bool" value="false"/>
    <property name="facing" value="W"/>
    <property name="generationLayer" value="ground"/>
    <property name="open" type="bool" value="true"/>
    <property name="role" value="DOOR"/>
    <property name="tags" value="boundary,door,connector,open,west"/>
    <property name="tileId" value="door.open_w"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.12"/>
   </properties>
  </tile>

  <tile id="28">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="facing" value="N"/>
    <property name="generationLayer" value="ground"/>
    <property name="open" type="bool" value="false"/>
    <property name="role" value="DOOR"/>
    <property name="tags" value="boundary,door,connector,closed,north"/>
    <property name="tileId" value="door.closed_n"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.12"/>
   </properties>
  </tile>

  <tile id="29">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="facing" value="E"/>
    <property name="generationLayer" value="ground"/>
    <property name="open" type="bool" value="false"/>
    <property name="role" value="DOOR"/>
    <property name="tags" value="boundary,door,connector,closed,east"/>
    <property name="tileId" value="door.closed_e"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.12"/>
   </properties>
  </tile>

  <tile id="30">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="facing" value="S"/>
    <property name="generationLayer" value="ground"/>
    <property name="open" type="bool" value="false"/>
    <property name="role" value="DOOR"/>
    <property name="tags" value="boundary,door,connector,closed,south"/>
    <property name="tileId" value="door.closed_s"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.12"/>
   </properties>
  </tile>

  <tile id="31">
   <properties>
    <property name="blocksSight" type="bool" value="true"/>
    <property name="facing" value="W"/>
    <property name="generationLayer" value="ground"/>
    <property name="open" type="bool" value="false"/>
    <property name="role" value="DOOR"/>
    <property name="tags" value="boundary,door,connector,closed,west"/>
    <property name="tileId" value="door.closed_w"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.12"/>
   </properties>
  </tile>

  <tile id="32">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="0"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_dot"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="33">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="1"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_n"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="34">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="2"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_e"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="35">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="3"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_ne"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="36">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="4"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_s"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="37">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="5"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_ns"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.5"/>
   </properties>
  </tile>

  <tile id="38">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="6"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_es"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="39">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="7"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_nes"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="40">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="8"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_w"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="41">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="9"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_nw"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="42">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="10"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_ew"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.5"/>
   </properties>
  </tile>

  <tile id="43">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="11"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_new"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="44">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="12"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_sw"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="45">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="13"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_nsw"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="46">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="14"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_esw"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="47">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="mask" type="int" value="15"/>
    <property name="role" value="PIT"/>
    <property name="tags" value="ground,dungeon,pit,water,channel,obstacle"/>
    <property name="tileId" value="pit.channel_nesw"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.3"/>
   </properties>
  </tile>

  <tile id="48">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="structure,power,altar"/>
    <property name="tileId" value="altar.nw"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="49">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="structure,power,altar"/>
    <property name="tileId" value="altar.n"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="50">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="structure,power,altar"/>
    <property name="tileId" value="altar.ne"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="51">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="structure,power,altar"/>
    <property name="tileId" value="altar.w"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="52">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="structure,power,altar,amulet,slot"/>
    <property name="tileId" value="altar.core"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="53">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="structure,power,altar"/>
    <property name="tileId" value="altar.e"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="54">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="structure,power,altar"/>
    <property name="tileId" value="altar.sw"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="55">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="structure,power,altar"/>
    <property name="tileId" value="altar.s"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="56">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="structure,power,altar"/>
    <property name="tileId" value="altar.se"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="57">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="ground,power,rune,corner"/>
    <property name="tileId" value="floor.rune_corner_nw"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="58">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="ground,power,rune,corner"/>
    <property name="tileId" value="floor.rune_corner_ne"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="59">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="ground,power,rune,corner"/>
    <property name="tileId" value="floor.rune_corner_se"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="60">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="ground,power,rune,corner"/>
    <property name="tileId" value="floor.rune_corner_sw"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="61">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="ground,power,rune,edge"/>
    <property name="tileId" value="floor.rune_edge_n"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="62">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="ground,power,rune,edge"/>
    <property name="tileId" value="floor.rune_edge_e"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="63">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="ground,power,rune,edge"/>
    <property name="tileId" value="floor.rune_edge_s"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="64">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="FLOOR"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="ground,power,rune,edge"/>
    <property name="tileId" value="floor.rune_edge_w"/>
    <property name="walkable" type="bool" value="true"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="65">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,shop,counter,end"/>
    <property name="tileId" value="counter.left"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="66">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,shop,counter"/>
    <property name="tileId" value="counter.mid"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="67">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,shop,counter,display"/>
    <property name="tileId" value="counter.display"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="68">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,shop,counter,end"/>
    <property name="tileId" value="counter.right"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="69">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,shop,counter,wing"/>
    <property name="tileId" value="counter.wing_l"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="70">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,shop,counter,wing"/>
    <property name="tileId" value="counter.wing_r"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="71">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,deck,npc"/>
    <property name="tileId" value="counter.keeper_floor"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="72">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,stall,npc,awning"/>
    <property name="tileId" value="stall.awning_l"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="73">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,stall,npc,awning"/>
    <property name="tileId" value="stall.awning_m"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="74">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,stall,npc,awning"/>
    <property name="tileId" value="stall.awning_r"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="75">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,stall,npc,post"/>
    <property name="tileId" value="stall.post_l"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="76">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,stall,npc,post"/>
    <property name="tileId" value="stall.post_r"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="77">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="furniture,shop,counter,display"/>
    <property name="tileId" value="counter.display_b"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="78">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="structure,power,altar,amulet,slot,filled"/>
    <property name="tileId" value="altar.core_filled"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>

  <tile id="79">
   <properties>
    <property name="generationLayer" value="ground"/>
    <property name="role" value="OBSTACLE"/>
    <property name="rotatable" type="bool" value="false"/>
    <property name="tags" value="structure,power,altar,amulet,slot,active"/>
    <property name="tileId" value="altar.core_active"/>
    <property name="walkable" type="bool" value="false"/>
    <property name="wfcWeight" type="float" value="0.1"/>
   </properties>
  </tile>
</tileset>
