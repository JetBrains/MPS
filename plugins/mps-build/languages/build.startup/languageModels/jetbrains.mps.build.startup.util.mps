<?xml version="1.0" encoding="UTF-8"?>
<model ref="r:0557cc4d-c1b6-4dcc-b443-b6bca6a7a6f6(jetbrains.mps.build.startup.util)">
  <persistence version="9" />
  <languages>
    <use id="7866978e-a0f0-4cc7-81bc-4d213d9375e1" name="jetbrains.mps.lang.smodel" version="19" />
    <use id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage" version="12" />
    <devkit ref="fbc25dd2-5da4-483a-8b19-70928e1b62d7(jetbrains.mps.devkit.general-purpose)" />
  </languages>
  <imports>
    <import index="s7om" ref="r:a930f08c-5447-4203-8f2e-507bb76fab12(jetbrains.mps.build.startup.structure)" />
    <import index="khy5" ref="r:6782bec3-b6b2-41c7-b127-59558bac4a8c(jetbrains.mps.build.startup.defaults)" />
    <import index="c17a" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.language(MPS.OpenAPI/)" />
    <import index="33ny" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util(JDK/)" />
    <import index="mhbf" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.model(MPS.OpenAPI/)" />
    <import index="w1kc" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel(MPS.Core/)" />
    <import index="wyt6" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.lang(JDK/)" />
    <import index="i51s" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.lang.smodel.generator.smodelAdapter(MPS.Core/)" />
    <import index="18ew" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.util(MPS.Core/)" />
    <import index="1ctc" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util.stream(JDK/)" />
    <import index="82uw" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util.function(JDK/)" />
  </imports>
  <registry>
    <language id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage">
      <concept id="1080223426719" name="jetbrains.mps.baseLanguage.structure.OrExpression" flags="nn" index="22lmx$" />
      <concept id="1219920932475" name="jetbrains.mps.baseLanguage.structure.VariableArityType" flags="in" index="8X2XB">
        <child id="1219921048460" name="componentType" index="8Xvag" />
      </concept>
      <concept id="1215693861676" name="jetbrains.mps.baseLanguage.structure.BaseAssignmentExpression" flags="nn" index="d038R">
        <child id="1068498886297" name="rValue" index="37vLTx" />
        <child id="1068498886295" name="lValue" index="37vLTJ" />
      </concept>
      <concept id="1202948039474" name="jetbrains.mps.baseLanguage.structure.InstanceMethodCallOperation" flags="nn" index="liA8E" />
      <concept id="1173175405605" name="jetbrains.mps.baseLanguage.structure.ArrayAccessExpression" flags="nn" index="AH0OO">
        <child id="1173175577737" name="index" index="AHEQo" />
        <child id="1173175590490" name="array" index="AHHXb" />
      </concept>
      <concept id="1154032098014" name="jetbrains.mps.baseLanguage.structure.AbstractLoopStatement" flags="nn" index="2LF5Ji">
        <child id="1154032183016" name="body" index="2LFqv$" />
      </concept>
      <concept id="1197027756228" name="jetbrains.mps.baseLanguage.structure.DotExpression" flags="nn" index="2OqwBi">
        <child id="1197027771414" name="operand" index="2Oq$k0" />
        <child id="1197027833540" name="operation" index="2OqNvi" />
      </concept>
      <concept id="1145552977093" name="jetbrains.mps.baseLanguage.structure.GenericNewExpression" flags="nn" index="2ShNRf">
        <child id="1145553007750" name="creator" index="2ShVmc" />
      </concept>
      <concept id="1070462154015" name="jetbrains.mps.baseLanguage.structure.StaticFieldDeclaration" flags="ig" index="Wx3nA" />
      <concept id="1070475926800" name="jetbrains.mps.baseLanguage.structure.StringLiteral" flags="nn" index="Xl_RD">
        <property id="1070475926801" name="value" index="Xl_RC" />
      </concept>
      <concept id="1081236700938" name="jetbrains.mps.baseLanguage.structure.StaticMethodDeclaration" flags="ig" index="2YIFZL" />
      <concept id="1081236700937" name="jetbrains.mps.baseLanguage.structure.StaticMethodCall" flags="nn" index="2YIFZM">
        <reference id="1144433194310" name="classConcept" index="1Pybhc" />
      </concept>
      <concept id="1070534058343" name="jetbrains.mps.baseLanguage.structure.NullLiteral" flags="nn" index="10Nm6u" />
      <concept id="1070534644030" name="jetbrains.mps.baseLanguage.structure.BooleanType" flags="in" index="10P_77" />
      <concept id="1070534760951" name="jetbrains.mps.baseLanguage.structure.ArrayType" flags="in" index="10Q1$e">
        <child id="1070534760952" name="componentType" index="10Q1$1" />
      </concept>
      <concept id="1068390468198" name="jetbrains.mps.baseLanguage.structure.ClassConcept" flags="ig" index="312cEu" />
      <concept id="1068431474542" name="jetbrains.mps.baseLanguage.structure.VariableDeclaration" flags="ng" index="33uBYm">
        <property id="1176718929932" name="isFinal" index="3TUv4t" />
        <child id="1068431790190" name="initializer" index="33vP2m" />
      </concept>
      <concept id="1513279640923991009" name="jetbrains.mps.baseLanguage.structure.IGenericClassCreator" flags="ngI" index="366HgL">
        <property id="1513279640906337053" name="inferTypeParams" index="373rjd" />
      </concept>
      <concept id="1068498886296" name="jetbrains.mps.baseLanguage.structure.VariableReference" flags="nn" index="37vLTw">
        <reference id="1068581517664" name="variableDeclaration" index="3cqZAo" />
      </concept>
      <concept id="1068498886292" name="jetbrains.mps.baseLanguage.structure.ParameterDeclaration" flags="ir" index="37vLTG" />
      <concept id="1068498886294" name="jetbrains.mps.baseLanguage.structure.AssignmentExpression" flags="nn" index="37vLTI" />
      <concept id="4972933694980447171" name="jetbrains.mps.baseLanguage.structure.BaseVariableDeclaration" flags="ng" index="19Szcq">
        <child id="5680397130376446158" name="type" index="1tU5fm" />
      </concept>
      <concept id="1068580123132" name="jetbrains.mps.baseLanguage.structure.BaseMethodDeclaration" flags="ng" index="3clF44">
        <child id="1068580123133" name="returnType" index="3clF45" />
        <child id="1068580123134" name="parameter" index="3clF46" />
        <child id="1068580123135" name="body" index="3clF47" />
      </concept>
      <concept id="1068580123152" name="jetbrains.mps.baseLanguage.structure.EqualsExpression" flags="nn" index="3clFbC" />
      <concept id="1068580123155" name="jetbrains.mps.baseLanguage.structure.ExpressionStatement" flags="nn" index="3clFbF">
        <child id="1068580123156" name="expression" index="3clFbG" />
      </concept>
      <concept id="1068580123159" name="jetbrains.mps.baseLanguage.structure.IfStatement" flags="nn" index="3clFbJ">
        <child id="1068580123160" name="condition" index="3clFbw" />
        <child id="1068580123161" name="ifTrue" index="3clFbx" />
        <child id="1206060520071" name="elsifClauses" index="3eNLev" />
      </concept>
      <concept id="1068580123136" name="jetbrains.mps.baseLanguage.structure.StatementList" flags="sn" stub="5293379017992965193" index="3clFbS">
        <child id="1068581517665" name="statement" index="3cqZAp" />
      </concept>
      <concept id="1068580123137" name="jetbrains.mps.baseLanguage.structure.BooleanConstant" flags="nn" index="3clFbT">
        <property id="1068580123138" name="value" index="3clFbU" />
      </concept>
      <concept id="1068580320020" name="jetbrains.mps.baseLanguage.structure.IntegerConstant" flags="nn" index="3cmrfG">
        <property id="1068580320021" name="value" index="3cmrfH" />
      </concept>
      <concept id="1068581242875" name="jetbrains.mps.baseLanguage.structure.PlusExpression" flags="nn" index="3cpWs3" />
      <concept id="1068581242878" name="jetbrains.mps.baseLanguage.structure.ReturnStatement" flags="nn" index="3cpWs6">
        <child id="1068581517676" name="expression" index="3cqZAk" />
      </concept>
      <concept id="1068581242864" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclarationStatement" flags="nn" index="3cpWs8">
        <child id="1068581242865" name="localVariableDeclaration" index="3cpWs9" />
      </concept>
      <concept id="1068581242867" name="jetbrains.mps.baseLanguage.structure.LongType" flags="in" index="3cpWsb" />
      <concept id="1068581242863" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclaration" flags="nr" index="3cpWsn" />
      <concept id="1068581517677" name="jetbrains.mps.baseLanguage.structure.VoidType" flags="in" index="3cqZAl" />
      <concept id="1206060495898" name="jetbrains.mps.baseLanguage.structure.ElsifClause" flags="ng" index="3eNFk2">
        <child id="1206060619838" name="condition" index="3eO9$A" />
        <child id="1206060644605" name="statementList" index="3eOfB_" />
      </concept>
      <concept id="1081506762703" name="jetbrains.mps.baseLanguage.structure.GreaterThanExpression" flags="nn" index="3eOSWO" />
      <concept id="1081516740877" name="jetbrains.mps.baseLanguage.structure.NotExpression" flags="nn" index="3fqX7Q">
        <child id="1081516765348" name="expression" index="3fr31v" />
      </concept>
      <concept id="1204053956946" name="jetbrains.mps.baseLanguage.structure.IMethodCall" flags="ngI" index="1ndlxa">
        <reference id="1068499141037" name="baseMethodDeclaration" index="37wK5l" />
        <child id="1068499141038" name="actualArgument" index="37wK5m" />
      </concept>
      <concept id="1212685548494" name="jetbrains.mps.baseLanguage.structure.ClassCreator" flags="nn" index="1pGfFk">
        <child id="1212687122400" name="typeParameter" index="1pMfVU" />
      </concept>
      <concept id="1107461130800" name="jetbrains.mps.baseLanguage.structure.Classifier" flags="ng" index="3pOWGL">
        <child id="5375687026011219971" name="member" index="jymVt" unordered="true" />
      </concept>
      <concept id="7812454656619025412" name="jetbrains.mps.baseLanguage.structure.LocalMethodCall" flags="nn" index="1rXfSq" />
      <concept id="1107535904670" name="jetbrains.mps.baseLanguage.structure.ClassifierType" flags="in" index="3uibUv">
        <reference id="1107535924139" name="classifier" index="3uigEE" />
        <child id="1109201940907" name="parameter" index="11_B2D" />
      </concept>
      <concept id="1081773326031" name="jetbrains.mps.baseLanguage.structure.BinaryOperation" flags="nn" index="3uHJSO">
        <child id="1081773367579" name="rightExpression" index="3uHU7w" />
        <child id="1081773367580" name="leftExpression" index="3uHU7B" />
      </concept>
      <concept id="1073239437375" name="jetbrains.mps.baseLanguage.structure.NotEqualsExpression" flags="nn" index="3y3z36" />
      <concept id="1178549954367" name="jetbrains.mps.baseLanguage.structure.IVisible" flags="ngI" index="1B3ioH">
        <child id="1178549979242" name="visibility" index="1B3o_S" />
      </concept>
      <concept id="1144226303539" name="jetbrains.mps.baseLanguage.structure.ForeachStatement" flags="nn" index="1DcWWT">
        <child id="1144226360166" name="iterable" index="1DdaDG" />
      </concept>
      <concept id="1144230876926" name="jetbrains.mps.baseLanguage.structure.AbstractForStatement" flags="nn" index="1DupvO">
        <child id="1144230900587" name="variable" index="1Duv9x" />
      </concept>
      <concept id="1082113931046" name="jetbrains.mps.baseLanguage.structure.ContinueStatement" flags="nn" index="3N13vt" />
      <concept id="1208890769693" name="jetbrains.mps.baseLanguage.structure.ArrayLengthOperation" flags="nn" index="1Rwk04" />
      <concept id="6329021646629104954" name="jetbrains.mps.baseLanguage.structure.SingleLineComment" flags="nn" index="3SKdUt">
        <child id="8356039341262087992" name="line" index="1aUNEU" />
      </concept>
      <concept id="1146644602865" name="jetbrains.mps.baseLanguage.structure.PublicVisibility" flags="nn" index="3Tm1VV" />
      <concept id="1146644623116" name="jetbrains.mps.baseLanguage.structure.PrivateVisibility" flags="nn" index="3Tm6S6" />
      <concept id="1080120340718" name="jetbrains.mps.baseLanguage.structure.AndExpression" flags="nn" index="1Wc70l" />
    </language>
    <language id="fd392034-7849-419d-9071-12563d152375" name="jetbrains.mps.baseLanguage.closures">
      <concept id="1199569711397" name="jetbrains.mps.baseLanguage.closures.structure.ClosureLiteral" flags="nn" index="1bVj0M">
        <child id="1199569906740" name="parameter" index="1bW2Oz" />
        <child id="1199569916463" name="body" index="1bW5cS" />
      </concept>
      <concept id="8992394414545679616" name="jetbrains.mps.baseLanguage.closures.structure.ClosureVarType" flags="ig" index="3VYd8j" />
    </language>
    <language id="7866978e-a0f0-4cc7-81bc-4d213d9375e1" name="jetbrains.mps.lang.smodel">
      <concept id="2644386474302386080" name="jetbrains.mps.lang.smodel.structure.PropertyIdRefExpression" flags="nn" index="355D3s">
        <reference id="2644386474302386081" name="conceptDeclaration" index="355D3t" />
        <reference id="2644386474302386082" name="propertyDeclaration" index="355D3u" />
      </concept>
      <concept id="2644386474301421077" name="jetbrains.mps.lang.smodel.structure.LinkIdRefExpression" flags="nn" index="359W_D">
        <reference id="2644386474301421078" name="conceptDeclaration" index="359W_E" />
        <reference id="2644386474301421079" name="linkDeclaration" index="359W_F" />
      </concept>
      <concept id="2644386474300074836" name="jetbrains.mps.lang.smodel.structure.ConceptIdRefExpression" flags="nn" index="35c_gC">
        <reference id="2644386474300074837" name="conceptDeclaration" index="35c_gD" />
      </concept>
      <concept id="1219352745532" name="jetbrains.mps.lang.smodel.structure.NodeRefExpression" flags="nn" index="3B5_sB">
        <reference id="1219352800908" name="referentNode" index="3B5MYn" />
      </concept>
      <concept id="1138055754698" name="jetbrains.mps.lang.smodel.structure.SNodeType" flags="in" index="3Tqbb2">
        <reference id="1138405853777" name="concept" index="ehGHo" />
      </concept>
    </language>
    <language id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core">
      <concept id="1169194658468" name="jetbrains.mps.lang.core.structure.INamedConcept" flags="ngI" index="TrEIO">
        <property id="1169194664001" name="name" index="TrG5h" />
      </concept>
    </language>
    <language id="c7fb639f-be78-4307-89b0-b5959c3fa8c8" name="jetbrains.mps.lang.text">
      <concept id="155656958578482948" name="jetbrains.mps.lang.text.structure.Word" flags="nn" index="3oM_SD">
        <property id="155656958578482949" name="value" index="3oM_SC" />
      </concept>
      <concept id="2535923850359271782" name="jetbrains.mps.lang.text.structure.Line" flags="nn" index="1PaTwC">
        <child id="2535923850359271783" name="elements" index="1PaTwD" />
      </concept>
    </language>
  </registry>
  <node concept="312cEu" id="3E3V7xVhWwO">
    <property role="TrG5h" value="DefaultStartupScript" />
    <node concept="2YIFZL" id="3E3V7xVhWz5" role="jymVt">
      <property role="TrG5h" value="getDefaultStartupScript" />
      <node concept="3clFbS" id="3E3V7xVhWz8" role="3clF47">
        <node concept="3clFbF" id="1qi0vDQLocA" role="3cqZAp">
          <node concept="3B5_sB" id="1qi0vDQJxUV" role="3clFbG">
            <ref role="3B5MYn" to="khy5:BJYGrH08Xx" resolve="MPSStartupScript_template" />
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="3E3V7xVhWyg" role="1B3o_S" />
      <node concept="3Tqbb2" id="3E3V7xVhWyC" role="3clF45">
        <ref role="ehGHo" to="s7om:3nFPImNgRk8" resolve="MpsStartupScript" />
      </node>
    </node>
    <node concept="3Tm1VV" id="3E3V7xVhWwP" role="1B3o_S" />
    <node concept="Wx3nA" id="3x5dqQ12hfl" role="jymVt">
      <property role="TrG5h" value="OPTIONS" />
      <property role="3TUv4t" value="true" />
      <node concept="3uibUv" id="3x5dqQ12hfm" role="1tU5fm">
        <ref role="3uigEE" to="c17a:~SProperty" resolve="SProperty" />
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12hfo" role="1B3o_S" />
      <node concept="355D3s" id="3x5dqQ12Ids" role="33vP2m">
        <ref role="355D3t" to="s7om:3nFPImNgRtc" resolve="SimpleVmOptions" />
        <ref role="355D3u" to="s7om:3nFPImNgRtd" resolve="options" />
      </node>
    </node>
    <node concept="Wx3nA" id="3x5dqQ12hfp" role="jymVt">
      <property role="TrG5h" value="COMMENTED" />
      <property role="3TUv4t" value="true" />
      <node concept="3uibUv" id="3x5dqQ12hfq" role="1tU5fm">
        <ref role="3uigEE" to="c17a:~SProperty" resolve="SProperty" />
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12hfs" role="1B3o_S" />
      <node concept="355D3s" id="3x5dqQ12LNT" role="33vP2m">
        <ref role="355D3t" to="s7om:3nFPImNgRtc" resolve="SimpleVmOptions" />
        <ref role="355D3u" to="s7om:54lRqzvvvMy" resolve="commented" />
      </node>
    </node>
    <node concept="Wx3nA" id="3x5dqQ12hft" role="jymVt">
      <property role="TrG5h" value="SIMPLE_VM_OPTION" />
      <property role="3TUv4t" value="true" />
      <node concept="3uibUv" id="3x5dqQ12hfu" role="1tU5fm">
        <ref role="3uigEE" to="c17a:~SConcept" resolve="SConcept" />
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12hfw" role="1B3o_S" />
      <node concept="35c_gC" id="3x5dqQ12O$E" role="33vP2m">
        <ref role="35c_gD" to="s7om:3nFPImNgRtc" resolve="SimpleVmOptions" />
      </node>
    </node>
    <node concept="2YIFZL" id="3x5dqQ12Rlt" role="jymVt">
      <property role="TrG5h" value="getVmOptionKey" />
      <node concept="37vLTG" id="3x5dqQ12Rlu" role="3clF46">
        <property role="TrG5h" value="option" />
        <node concept="3uibUv" id="3x5dqQ12Rlv" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
      <node concept="3clFbS" id="3x5dqQ18Mw$" role="3clF47">
        <node concept="3clFbJ" id="3x5dqQ18Mvk" role="3cqZAp">
          <node concept="22lmx$" id="3x5dqQ18Mvl" role="3clFbw">
            <node concept="3clFbC" id="3x5dqQ18Mvm" role="3uHU7B">
              <node concept="37vLTw" id="3x5dqQ18Mvn" role="3uHU7B">
                <ref role="3cqZAo" node="3x5dqQ12Rlu" resolve="option" />
              </node>
              <node concept="10Nm6u" id="3x5dqQ18Mvo" role="3uHU7w" />
            </node>
            <node concept="3fqX7Q" id="3x5dqQ18Mvp" role="3uHU7w">
              <node concept="2OqwBi" id="3x5dqQ18MyI" role="3fr31v">
                <node concept="37vLTw" id="3x5dqQ18Mx5" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ12Rlu" resolve="option" />
                </node>
                <node concept="liA8E" id="3x5dqQ18MyJ" role="2OqNvi">
                  <ref role="37wK5l" to="wyt6:~String.matches(java.lang.String)" resolve="matches" />
                  <node concept="Xl_RD" id="3x5dqQ18MyK" role="37wK5m">
                    <property role="Xl_RC" value="\\S+" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ18Mvu" role="3clFbx">
            <node concept="3cpWs6" id="3x5dqQ18Mvs" role="3cqZAp">
              <node concept="10Nm6u" id="3x5dqQ18Mvt" role="3cqZAk" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ18Mvw" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ18Mvv" role="3cpWs9">
            <property role="TrG5h" value="parts" />
            <node concept="10Q1$e" id="3x5dqQ18Mvy" role="1tU5fm">
              <node concept="3uibUv" id="3x5dqQ18Mvx" role="10Q1$1">
                <ref role="3uigEE" to="wyt6:~String" resolve="String" />
              </node>
            </node>
            <node concept="2OqwBi" id="3x5dqQ18MyY" role="33vP2m">
              <node concept="37vLTw" id="3x5dqQ18Mxa" role="2Oq$k0">
                <ref role="3cqZAo" node="3x5dqQ12Rlu" resolve="option" />
              </node>
              <node concept="liA8E" id="3x5dqQ18MyZ" role="2OqNvi">
                <ref role="37wK5l" to="wyt6:~String.split(java.lang.String,int)" resolve="split" />
                <node concept="Xl_RD" id="3x5dqQ18Mz0" role="37wK5m">
                  <property role="Xl_RC" value="=" />
                </node>
                <node concept="3cmrfG" id="3x5dqQ18Mz1" role="37wK5m">
                  <property role="3cmrfH" value="3" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ18MvB" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ18MvA" role="3cpWs9">
            <property role="TrG5h" value="key" />
            <node concept="3uibUv" id="3x5dqQ18MvC" role="1tU5fm">
              <ref role="3uigEE" to="wyt6:~String" resolve="String" />
            </node>
            <node concept="AH0OO" id="3x5dqQ18MvD" role="33vP2m">
              <node concept="37vLTw" id="3x5dqQ18MvE" role="AHHXb">
                <ref role="3cqZAo" node="3x5dqQ18Mvv" resolve="parts" />
              </node>
              <node concept="3cmrfG" id="3x5dqQ18MvF" role="AHEQo">
                <property role="3cmrfH" value="0" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="3x5dqQ18MvG" role="3cqZAp">
          <node concept="22lmx$" id="3x5dqQ18MvH" role="3clFbw">
            <node concept="2OqwBi" id="3x5dqQ18Mzg" role="3uHU7B">
              <node concept="37vLTw" id="3x5dqQ18Mxg" role="2Oq$k0">
                <ref role="3cqZAo" node="3x5dqQ18MvA" resolve="key" />
              </node>
              <node concept="liA8E" id="3x5dqQ18Mzh" role="2OqNvi">
                <ref role="37wK5l" to="wyt6:~String.matches(java.lang.String)" resolve="matches" />
                <node concept="Xl_RD" id="3x5dqQ18Mzi" role="37wK5m">
                  <property role="Xl_RC" value="-D.+" />
                </node>
              </node>
            </node>
            <node concept="1Wc70l" id="3x5dqQ18MvK" role="3uHU7w">
              <node concept="3eOSWO" id="3x5dqQ18MvL" role="3uHU7B">
                <node concept="2OqwBi" id="3x5dqQ18Mxm" role="3uHU7B">
                  <node concept="37vLTw" id="3x5dqQ18Mxl" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ18Mvv" resolve="parts" />
                  </node>
                  <node concept="1Rwk04" id="3x5dqQ18MGS" role="2OqNvi" />
                </node>
                <node concept="3cmrfG" id="3x5dqQ18MvN" role="3uHU7w">
                  <property role="3cmrfH" value="1" />
                </node>
              </node>
              <node concept="2OqwBi" id="3x5dqQ18Mzx" role="3uHU7w">
                <node concept="37vLTw" id="3x5dqQ18Mxq" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ18MvA" resolve="key" />
                </node>
                <node concept="liA8E" id="3x5dqQ18Mzy" role="2OqNvi">
                  <ref role="37wK5l" to="wyt6:~String.matches(java.lang.String)" resolve="matches" />
                  <node concept="Xl_RD" id="3x5dqQ18Mzz" role="37wK5m">
                    <property role="Xl_RC" value="-XX:[A-Za-z][A-Za-z0-9_]*|--(enable-native-access|illegal-native-access|add-modules|limit-modules|module-path|upgrade-module-path|class-path)|-agentlib:[A-Za-z0-9_]+" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ18MvR" role="3clFbx">
            <node concept="3cpWs6" id="3x5dqQ18MvS" role="3cqZAp">
              <node concept="37vLTw" id="3x5dqQ18MvT" role="3cqZAk">
                <ref role="3cqZAo" node="3x5dqQ18MvA" resolve="key" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="3x5dqQ18MvU" role="3cqZAp">
          <node concept="2OqwBi" id="3x5dqQ18MzL" role="3clFbw">
            <node concept="37vLTw" id="3x5dqQ18Mxv" role="2Oq$k0">
              <ref role="3cqZAo" node="3x5dqQ12Rlu" resolve="option" />
            </node>
            <node concept="liA8E" id="3x5dqQ18MzM" role="2OqNvi">
              <ref role="37wK5l" to="wyt6:~String.matches(java.lang.String)" resolve="matches" />
              <node concept="Xl_RD" id="3x5dqQ18MzN" role="37wK5m">
                <property role="Xl_RC" value="-XX:[+-][A-Za-z][A-Za-z0-9_]*" />
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ18Mw2" role="3clFbx">
            <node concept="3cpWs6" id="3x5dqQ18MvX" role="3cqZAp">
              <node concept="3cpWs3" id="3x5dqQ18MvY" role="3cqZAk">
                <node concept="Xl_RD" id="3x5dqQ18MvZ" role="3uHU7B">
                  <property role="Xl_RC" value="-XX:" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ18M$1" role="3uHU7w">
                  <node concept="37vLTw" id="3x5dqQ18Mx$" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ12Rlu" resolve="option" />
                  </node>
                  <node concept="liA8E" id="3x5dqQ18M$2" role="2OqNvi">
                    <ref role="37wK5l" to="wyt6:~String.substring(int)" resolve="substring" />
                    <node concept="3cmrfG" id="3x5dqQ18M$3" role="37wK5m">
                      <property role="3cmrfH" value="5" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="3x5dqQ18Mw3" role="3cqZAp">
          <node concept="2OqwBi" id="3x5dqQ18M$h" role="3clFbw">
            <node concept="37vLTw" id="3x5dqQ18MxD" role="2Oq$k0">
              <ref role="3cqZAo" node="3x5dqQ12Rlu" resolve="option" />
            </node>
            <node concept="liA8E" id="3x5dqQ18M$i" role="2OqNvi">
              <ref role="37wK5l" to="wyt6:~String.matches(java.lang.String)" resolve="matches" />
              <node concept="Xl_RD" id="3x5dqQ18M$j" role="37wK5m">
                <property role="Xl_RC" value="-X(mx|ms|ss|mn)[0-9]+[kKmMgGtT]?" />
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ18Mwa" role="3clFbx">
            <node concept="3cpWs6" id="3x5dqQ18Mw6" role="3cqZAp">
              <node concept="2OqwBi" id="3x5dqQ18M$x" role="3cqZAk">
                <node concept="37vLTw" id="3x5dqQ18MxI" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ12Rlu" resolve="option" />
                </node>
                <node concept="liA8E" id="3x5dqQ18M$y" role="2OqNvi">
                  <ref role="37wK5l" to="wyt6:~String.substring(int,int)" resolve="substring" />
                  <node concept="3cmrfG" id="3x5dqQ18M$z" role="37wK5m">
                    <property role="3cmrfH" value="0" />
                  </node>
                  <node concept="3cmrfG" id="3x5dqQ18M$$" role="37wK5m">
                    <property role="3cmrfH" value="4" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="3x5dqQ18Mwb" role="3cqZAp">
          <node concept="1Wc70l" id="3x5dqQ18Mwc" role="3clFbw">
            <node concept="1Wc70l" id="3x5dqQ18Mwd" role="3uHU7B">
              <node concept="3clFbC" id="3x5dqQ18Mwe" role="3uHU7B">
                <node concept="2OqwBi" id="3x5dqQ18MxP" role="3uHU7B">
                  <node concept="37vLTw" id="3x5dqQ18MxO" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ18Mvv" resolve="parts" />
                  </node>
                  <node concept="1Rwk04" id="3x5dqQ18MGT" role="2OqNvi" />
                </node>
                <node concept="3cmrfG" id="3x5dqQ18Mwg" role="3uHU7w">
                  <property role="3cmrfH" value="3" />
                </node>
              </node>
              <node concept="3fqX7Q" id="3x5dqQ18Mwh" role="3uHU7w">
                <node concept="2OqwBi" id="3x5dqQ18Myq" role="3fr31v">
                  <node concept="AH0OO" id="3x5dqQ18Mwj" role="2Oq$k0">
                    <node concept="37vLTw" id="3x5dqQ18Mwk" role="AHHXb">
                      <ref role="3cqZAo" node="3x5dqQ18Mvv" resolve="parts" />
                    </node>
                    <node concept="3cmrfG" id="3x5dqQ18Mwl" role="AHEQo">
                      <property role="3cmrfH" value="1" />
                    </node>
                  </node>
                  <node concept="liA8E" id="3x5dqQ18Myr" role="2OqNvi">
                    <ref role="37wK5l" to="wyt6:~String.isEmpty()" resolve="isEmpty" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="2OqwBi" id="3x5dqQ18M$N" role="3uHU7w">
              <node concept="37vLTw" id="3x5dqQ18Myu" role="2Oq$k0">
                <ref role="3cqZAo" node="3x5dqQ18MvA" resolve="key" />
              </node>
              <node concept="liA8E" id="3x5dqQ18M$O" role="2OqNvi">
                <ref role="37wK5l" to="wyt6:~String.matches(java.lang.String)" resolve="matches" />
                <node concept="Xl_RD" id="3x5dqQ18M$P" role="37wK5m">
                  <property role="Xl_RC" value="--(add-opens|add-exports|add-reads|patch-module)" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ18Mwp" role="3clFbx">
            <node concept="3cpWs6" id="3x5dqQ18Mwq" role="3cqZAp">
              <node concept="3cpWs3" id="3x5dqQ18Mwr" role="3cqZAk">
                <node concept="3cpWs3" id="3x5dqQ18Mws" role="3uHU7B">
                  <node concept="37vLTw" id="3x5dqQ18Mwt" role="3uHU7B">
                    <ref role="3cqZAo" node="3x5dqQ18MvA" resolve="key" />
                  </node>
                  <node concept="Xl_RD" id="3x5dqQ18Mwu" role="3uHU7w">
                    <property role="Xl_RC" value="=" />
                  </node>
                </node>
                <node concept="AH0OO" id="3x5dqQ18Mwv" role="3uHU7w">
                  <node concept="37vLTw" id="3x5dqQ18Mww" role="AHHXb">
                    <ref role="3cqZAo" node="3x5dqQ18Mvv" resolve="parts" />
                  </node>
                  <node concept="3cmrfG" id="3x5dqQ18Mwx" role="AHEQo">
                    <property role="3cmrfH" value="1" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="3x5dqQ18Mwy" role="3cqZAp">
          <node concept="10Nm6u" id="3x5dqQ18Mwz" role="3cqZAk" />
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12Rn8" role="1B3o_S" />
      <node concept="3uibUv" id="3x5dqQ12Rn9" role="3clF45">
        <ref role="3uigEE" to="wyt6:~String" resolve="String" />
      </node>
    </node>
    <node concept="2YIFZL" id="2j4CTjgzoNY" role="jymVt">
      <property role="TrG5h" value="matchingExcept" />
      <node concept="37vLTG" id="2j4CTjgzoNZ" role="3clF46">
        <property role="TrG5h" value="ignoredProperties" />
        <node concept="8X2XB" id="2j4CTjgzoO1" role="1tU5fm">
          <node concept="3uibUv" id="2j4CTjgzoO0" role="8Xvag">
            <ref role="3uigEE" to="c17a:~SProperty" resolve="SProperty" />
          </node>
        </node>
      </node>
      <node concept="3clFbS" id="2j4CTjgzoO2" role="3clF47">
        <node concept="3cpWs8" id="2j4CTjgzoO4" role="3cqZAp">
          <node concept="3cpWsn" id="2j4CTjgzoO3" role="3cpWs9">
            <property role="TrG5h" value="ignored" />
            <node concept="3uibUv" id="2j4CTjgzoO5" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~List" resolve="List" />
              <node concept="3uibUv" id="2j4CTjgzoO6" role="11_B2D">
                <ref role="3uigEE" to="c17a:~SProperty" resolve="SProperty" />
              </node>
            </node>
            <node concept="2YIFZM" id="2j4CTjgzp4A" role="33vP2m">
              <ref role="1Pybhc" to="33ny:~Arrays" resolve="Arrays" />
              <ref role="37wK5l" to="33ny:~Arrays.asList(java.lang.Object...)" resolve="asList" />
              <node concept="37vLTw" id="2j4CTjgzp4B" role="37wK5m">
                <ref role="3cqZAo" node="2j4CTjgzoNZ" resolve="ignoredProperties" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="2j4CTjgzoOa" role="3cqZAp">
          <node concept="3cpWsn" id="2j4CTjgzoO9" role="3cpWs9">
            <property role="TrG5h" value="properties" />
            <node concept="3uibUv" id="2j4CTjgzoOb" role="1tU5fm">
              <ref role="3uigEE" to="w1kc:~SNodeMatcher$PropertyMatchStrategy" resolve="SNodeMatcher.PropertyMatchStrategy" />
            </node>
            <node concept="1bVj0M" id="2j4CTjgzoOc" role="33vP2m">
              <node concept="37vLTG" id="2j4CTjgzoOd" role="1bW2Oz">
                <property role="TrG5h" value="left" />
                <node concept="3VYd8j" id="2j4CTjgzoOe" role="1tU5fm" />
              </node>
              <node concept="37vLTG" id="2j4CTjgzoOf" role="1bW2Oz">
                <property role="TrG5h" value="right" />
                <node concept="3VYd8j" id="2j4CTjgzoOg" role="1tU5fm" />
              </node>
              <node concept="37vLTG" id="2j4CTjgzoOh" role="1bW2Oz">
                <property role="TrG5h" value="property" />
                <node concept="3VYd8j" id="2j4CTjgzoOi" role="1tU5fm" />
              </node>
              <node concept="3clFbS" id="2j4CTjgzoOs" role="1bW5cS">
                <node concept="3clFbF" id="2j4CTjgzoOj" role="3cqZAp">
                  <node concept="22lmx$" id="2j4CTjgzoOk" role="3clFbG">
                    <node concept="2OqwBi" id="2j4CTjgzp9W" role="3uHU7B">
                      <node concept="37vLTw" id="2j4CTjgzp4E" role="2Oq$k0">
                        <ref role="3cqZAo" node="2j4CTjgzoO3" resolve="ignored" />
                      </node>
                      <node concept="liA8E" id="2j4CTjgzp9X" role="2OqNvi">
                        <ref role="37wK5l" to="33ny:~List.contains(java.lang.Object)" resolve="contains" />
                        <node concept="37vLTw" id="2j4CTjgzp9Y" role="37wK5m">
                          <ref role="3cqZAo" node="2j4CTjgzoOh" resolve="property" />
                        </node>
                      </node>
                    </node>
                    <node concept="2YIFZM" id="2j4CTjgzp4J" role="3uHU7w">
                      <ref role="1Pybhc" to="33ny:~Objects" resolve="Objects" />
                      <ref role="37wK5l" to="33ny:~Objects.equals(java.lang.Object,java.lang.Object)" resolve="equals" />
                      <node concept="2OqwBi" id="2j4CTjgzpFS" role="37wK5m">
                        <node concept="37vLTw" id="2j4CTjgzpa1" role="2Oq$k0">
                          <ref role="3cqZAo" node="2j4CTjgzoOd" resolve="left" />
                        </node>
                        <node concept="liA8E" id="2j4CTjgzpFT" role="2OqNvi">
                          <ref role="37wK5l" to="mhbf:~SNode.getProperty(org.jetbrains.mps.openapi.language.SProperty)" resolve="getProperty" />
                          <node concept="37vLTw" id="2j4CTjgzpFU" role="37wK5m">
                            <ref role="3cqZAo" node="2j4CTjgzoOh" resolve="property" />
                          </node>
                        </node>
                      </node>
                      <node concept="2OqwBi" id="2j4CTjgzpKA" role="37wK5m">
                        <node concept="37vLTw" id="2j4CTjgzpa6" role="2Oq$k0">
                          <ref role="3cqZAo" node="2j4CTjgzoOf" resolve="right" />
                        </node>
                        <node concept="liA8E" id="2j4CTjgzpKB" role="2OqNvi">
                          <ref role="37wK5l" to="mhbf:~SNode.getProperty(org.jetbrains.mps.openapi.language.SProperty)" resolve="getProperty" />
                          <node concept="37vLTw" id="2j4CTjgzpKC" role="37wK5m">
                            <ref role="3cqZAo" node="2j4CTjgzoOh" resolve="property" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="2j4CTjgzoOt" role="3cqZAp">
          <node concept="2OqwBi" id="2j4CTjgzpay" role="3cqZAk">
            <node concept="2ShNRf" id="2j4CTjgzp4W" role="2Oq$k0">
              <node concept="1pGfFk" id="2j4CTjgzp4Y" role="2ShVmc">
                <ref role="37wK5l" to="w1kc:~SNodeMatcher.&lt;init&gt;()" resolve="SNodeMatcher" />
              </node>
            </node>
            <node concept="liA8E" id="2j4CTjgzpaz" role="2OqNvi">
              <ref role="37wK5l" to="w1kc:~SNodeMatcher.with(jetbrains.mps.smodel.SNodeMatcher$PropertyMatchStrategy)" resolve="with" />
              <node concept="37vLTw" id="2j4CTjgzpa$" role="37wK5m">
                <ref role="3cqZAo" node="2j4CTjgzoO9" resolve="properties" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="2j4CTjgzoOx" role="1B3o_S" />
      <node concept="3uibUv" id="2j4CTjgzoOy" role="3clF45">
        <ref role="3uigEE" to="w1kc:~SNodeMatcher" resolve="SNodeMatcher" />
      </node>
    </node>
    <node concept="2YIFZL" id="2j4CTjgzoOz" role="jymVt">
      <property role="TrG5h" value="sameVmOptionKey" />
      <node concept="37vLTG" id="2j4CTjgzoO$" role="3clF46">
        <property role="TrG5h" value="left" />
        <node concept="3uibUv" id="2j4CTjgzoO_" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="37vLTG" id="2j4CTjgzoOA" role="3clF46">
        <property role="TrG5h" value="right" />
        <node concept="3uibUv" id="2j4CTjgzoOB" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="3clFbS" id="2j4CTjgzoOC" role="3clF47">
        <node concept="3clFbJ" id="2j4CTjgzoOD" role="3cqZAp">
          <node concept="22lmx$" id="2j4CTjgzoOE" role="3clFbw">
            <node concept="3fqX7Q" id="2j4CTjgzoOF" role="3uHU7B">
              <node concept="2OqwBi" id="2j4CTjgzpKU" role="3fr31v">
                <node concept="2OqwBi" id="2j4CTjgzpaQ" role="2Oq$k0">
                  <node concept="37vLTw" id="2j4CTjgzp59" role="2Oq$k0">
                    <ref role="3cqZAo" node="2j4CTjgzoO$" resolve="left" />
                  </node>
                  <node concept="liA8E" id="2j4CTjgzpaR" role="2OqNvi">
                    <ref role="37wK5l" to="mhbf:~SNode.getConcept()" resolve="getConcept" />
                  </node>
                </node>
                <node concept="liA8E" id="2j4CTjgzpKV" role="2OqNvi">
                  <ref role="37wK5l" to="wyt6:~Object.equals(java.lang.Object)" resolve="equals" />
                  <node concept="37vLTw" id="2j4CTjgzpKW" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12hft" resolve="SIMPLE_VM_OPTION" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3fqX7Q" id="2j4CTjgzoOJ" role="3uHU7w">
              <node concept="2OqwBi" id="2j4CTjgzpLe" role="3fr31v">
                <node concept="2OqwBi" id="2j4CTjgzpb9" role="2Oq$k0">
                  <node concept="37vLTw" id="2j4CTjgzp5l" role="2Oq$k0">
                    <ref role="3cqZAo" node="2j4CTjgzoOA" resolve="right" />
                  </node>
                  <node concept="liA8E" id="2j4CTjgzpba" role="2OqNvi">
                    <ref role="37wK5l" to="mhbf:~SNode.getConcept()" resolve="getConcept" />
                  </node>
                </node>
                <node concept="liA8E" id="2j4CTjgzpLf" role="2OqNvi">
                  <ref role="37wK5l" to="wyt6:~Object.equals(java.lang.Object)" resolve="equals" />
                  <node concept="37vLTw" id="2j4CTjgzpLg" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12hft" resolve="SIMPLE_VM_OPTION" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="2j4CTjgzoOP" role="3clFbx">
            <node concept="3cpWs6" id="2j4CTjgzoON" role="3cqZAp">
              <node concept="3clFbT" id="2j4CTjgzoOO" role="3cqZAk" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="2j4CTjgzoOR" role="3cqZAp">
          <node concept="3cpWsn" id="2j4CTjgzoOQ" role="3cpWs9">
            <property role="TrG5h" value="key" />
            <node concept="3uibUv" id="2j4CTjgzoOS" role="1tU5fm">
              <ref role="3uigEE" to="wyt6:~String" resolve="String" />
            </node>
            <node concept="1rXfSq" id="2j4CTjgzoOT" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12Rlt" resolve="getVmOptionKey" />
              <node concept="2OqwBi" id="2j4CTjgzpbk" role="37wK5m">
                <node concept="37vLTw" id="2j4CTjgzp5p" role="2Oq$k0">
                  <ref role="3cqZAo" node="2j4CTjgzoO$" resolve="left" />
                </node>
                <node concept="liA8E" id="2j4CTjgzpbl" role="2OqNvi">
                  <ref role="37wK5l" to="mhbf:~SNode.getProperty(org.jetbrains.mps.openapi.language.SProperty)" resolve="getProperty" />
                  <node concept="37vLTw" id="2j4CTjgzpbm" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12hfl" resolve="OPTIONS" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="2j4CTjgzoOW" role="3cqZAp">
          <node concept="1Wc70l" id="2j4CTjgzoOX" role="3cqZAk">
            <node concept="3y3z36" id="2j4CTjgzoOY" role="3uHU7B">
              <node concept="37vLTw" id="2j4CTjgzoOZ" role="3uHU7B">
                <ref role="3cqZAo" node="2j4CTjgzoOQ" resolve="key" />
              </node>
              <node concept="10Nm6u" id="2j4CTjgzoP0" role="3uHU7w" />
            </node>
            <node concept="2OqwBi" id="2j4CTjgzpb_" role="3uHU7w">
              <node concept="37vLTw" id="2j4CTjgzp5u" role="2Oq$k0">
                <ref role="3cqZAo" node="2j4CTjgzoOQ" resolve="key" />
              </node>
              <node concept="liA8E" id="2j4CTjgzpbA" role="2OqNvi">
                <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                <node concept="1rXfSq" id="2j4CTjgzpbB" role="37wK5m">
                  <ref role="37wK5l" node="3x5dqQ12Rlt" resolve="getVmOptionKey" />
                  <node concept="2OqwBi" id="2j4CTjgzpXD" role="37wK5m">
                    <node concept="37vLTw" id="2j4CTjgzpLj" role="2Oq$k0">
                      <ref role="3cqZAo" node="2j4CTjgzoOA" resolve="right" />
                    </node>
                    <node concept="liA8E" id="2j4CTjgzpXE" role="2OqNvi">
                      <ref role="37wK5l" to="mhbf:~SNode.getProperty(org.jetbrains.mps.openapi.language.SProperty)" resolve="getProperty" />
                      <node concept="37vLTw" id="2j4CTjgzpXF" role="37wK5m">
                        <ref role="3cqZAo" node="3x5dqQ12hfl" resolve="OPTIONS" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="2j4CTjgzoP5" role="1B3o_S" />
      <node concept="10P_77" id="2j4CTjgzoP6" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="2j4CTjgzoP7" role="jymVt">
      <property role="TrG5h" value="matchUnmatched" />
      <node concept="37vLTG" id="2j4CTjgzoP8" role="3clF46">
        <property role="TrG5h" value="current" />
        <node concept="3uibUv" id="2j4CTjgzoP9" role="1tU5fm">
          <ref role="3uigEE" to="33ny:~List" resolve="List" />
          <node concept="3uibUv" id="2j4CTjgzoPa" role="11_B2D">
            <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="2j4CTjgzoPb" role="3clF46">
        <property role="TrG5h" value="expected" />
        <node concept="3uibUv" id="2j4CTjgzoPc" role="1tU5fm">
          <ref role="3uigEE" to="33ny:~List" resolve="List" />
          <node concept="3uibUv" id="2j4CTjgzoPd" role="11_B2D">
            <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="2j4CTjgzoPe" role="3clF46">
        <property role="TrG5h" value="matches" />
        <node concept="3uibUv" id="2j4CTjgzoPf" role="1tU5fm">
          <ref role="3uigEE" to="33ny:~Map" resolve="Map" />
          <node concept="3uibUv" id="2j4CTjgzoPg" role="11_B2D">
            <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          </node>
          <node concept="3uibUv" id="2j4CTjgzoPh" role="11_B2D">
            <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="2j4CTjgzoPi" role="3clF46">
        <property role="TrG5h" value="equivalent" />
        <node concept="3uibUv" id="2j4CTjgzoPj" role="1tU5fm">
          <ref role="3uigEE" to="82uw:~BiPredicate" resolve="BiPredicate" />
          <node concept="3uibUv" id="2j4CTjgzoPk" role="11_B2D">
            <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          </node>
          <node concept="3uibUv" id="2j4CTjgzoPl" role="11_B2D">
            <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="2j4CTjgzoPm" role="3clF46">
        <property role="TrG5h" value="requireUniqueMatch" />
        <node concept="10P_77" id="2j4CTjgzoPn" role="1tU5fm" />
      </node>
      <node concept="3clFbS" id="2j4CTjgzoPo" role="3clF47">
        <node concept="3cpWs8" id="2j4CTjgzoPy" role="3cqZAp">
          <node concept="3cpWsn" id="2j4CTjgzoPx" role="3cpWs9">
            <property role="TrG5h" value="matchedNodes" />
            <node concept="3uibUv" id="2j4CTjgzoPz" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~Set" resolve="Set" />
              <node concept="3uibUv" id="2j4CTjgzoP$" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
            </node>
            <node concept="2ShNRf" id="2j4CTjgzp5C" role="33vP2m">
              <node concept="1pGfFk" id="2j4CTjgzp6k" role="2ShVmc">
                <property role="373rjd" value="true" />
                <ref role="37wK5l" to="33ny:~HashSet.&lt;init&gt;(java.util.Collection)" resolve="HashSet" />
                <node concept="2OqwBi" id="2j4CTjgzpP4" role="37wK5m">
                  <node concept="37vLTw" id="2j4CTjgzpft" role="2Oq$k0">
                    <ref role="3cqZAo" node="2j4CTjgzoPe" resolve="matches" />
                  </node>
                  <node concept="liA8E" id="2j4CTjgzpP5" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~Map.values()" resolve="values" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="1DcWWT" id="2j4CTjgzoPp" role="3cqZAp">
          <node concept="37vLTw" id="2j4CTjgzoQF" role="1DdaDG">
            <ref role="3cqZAo" node="2j4CTjgzoPb" resolve="expected" />
          </node>
          <node concept="3cpWsn" id="2j4CTjgzoQC" role="1Duv9x">
            <property role="TrG5h" value="template" />
            <node concept="3uibUv" id="2j4CTjgzoQE" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
          </node>
          <node concept="3clFbS" id="2j4CTjgzoPr" role="2LFqv$">
            <node concept="3clFbJ" id="2j4CTjgzoPs" role="3cqZAp">
              <node concept="2OqwBi" id="2j4CTjgzpfo" role="3clFbw">
                <node concept="37vLTw" id="2j4CTjgzp5_" role="2Oq$k0">
                  <ref role="3cqZAo" node="2j4CTjgzoPe" resolve="matches" />
                </node>
                <node concept="liA8E" id="2j4CTjgzpfp" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~Map.containsKey(java.lang.Object)" resolve="containsKey" />
                  <node concept="37vLTw" id="2j4CTjgzpfq" role="37wK5m">
                    <ref role="3cqZAo" node="2j4CTjgzoQC" resolve="template" />
                  </node>
                </node>
              </node>
              <node concept="3clFbS" id="2j4CTjgzoPw" role="3clFbx">
                <node concept="3N13vt" id="2j4CTjgzoPv" role="3cqZAp" />
              </node>
            </node>
            <node concept="3cpWs8" id="2j4CTjgzoPC" role="3cqZAp">
              <node concept="3cpWsn" id="2j4CTjgzoPB" role="3cpWs9">
                <property role="TrG5h" value="candidates" />
                <node concept="3uibUv" id="2j4CTjgzoPD" role="1tU5fm">
                  <ref role="3uigEE" to="33ny:~List" resolve="List" />
                  <node concept="3uibUv" id="2j4CTjgzoPE" role="11_B2D">
                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                  </node>
                </node>
                <node concept="2ShNRf" id="2j4CTjg$eb8" role="33vP2m">
                  <node concept="1pGfFk" id="2j4CTjg$ebd" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" to="33ny:~ArrayList.&lt;init&gt;()" resolve="ArrayList" />
                    <node concept="3uibUv" id="2j4CTjg$ebe" role="1pMfVU">
                      <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="1DcWWT" id="2j4CTjg$qLn" role="3cqZAp">
              <node concept="37vLTw" id="2j4CTjg$qLD" role="1DdaDG">
                <ref role="3cqZAo" node="2j4CTjgzoP8" resolve="current" />
              </node>
              <node concept="3cpWsn" id="2j4CTjg$qLA" role="1Duv9x">
                <property role="TrG5h" value="node" />
                <node concept="3uibUv" id="2j4CTjg$qLC" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
              </node>
              <node concept="3clFbS" id="2j4CTjg$qLp" role="2LFqv$">
                <node concept="3clFbJ" id="2j4CTjg$qLq" role="3cqZAp">
                  <node concept="1Wc70l" id="2j4CTjg$qLr" role="3clFbw">
                    <node concept="3fqX7Q" id="2j4CTjg$qLs" role="3uHU7B">
                      <node concept="2OqwBi" id="2j4CTjg$qNZ" role="3fr31v">
                        <node concept="37vLTw" id="2j4CTjg$qLG" role="2Oq$k0">
                          <ref role="3cqZAo" node="2j4CTjgzoPx" resolve="matchedNodes" />
                        </node>
                        <node concept="liA8E" id="2j4CTjg$qO0" role="2OqNvi">
                          <ref role="37wK5l" to="33ny:~Set.contains(java.lang.Object)" resolve="contains" />
                          <node concept="37vLTw" id="2j4CTjg$qO1" role="37wK5m">
                            <ref role="3cqZAo" node="2j4CTjg$qLA" resolve="node" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="2OqwBi" id="2j4CTjg$qOY" role="3uHU7w">
                      <node concept="37vLTw" id="2j4CTjg$qLL" role="2Oq$k0">
                        <ref role="3cqZAo" node="2j4CTjgzoPi" resolve="equivalent" />
                      </node>
                      <node concept="liA8E" id="2j4CTjg$qOZ" role="2OqNvi">
                        <ref role="37wK5l" to="82uw:~BiPredicate.test(java.lang.Object,java.lang.Object)" resolve="test" />
                        <node concept="37vLTw" id="2j4CTjg$qP0" role="37wK5m">
                          <ref role="3cqZAo" node="2j4CTjg$qLA" resolve="node" />
                        </node>
                        <node concept="37vLTw" id="2j4CTjg$qP1" role="37wK5m">
                          <ref role="3cqZAo" node="2j4CTjgzoQC" resolve="template" />
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="3clFbS" id="2j4CTjg$qL_" role="3clFbx">
                    <node concept="3clFbF" id="2j4CTjg$qLy" role="3cqZAp">
                      <node concept="2OqwBi" id="2j4CTjg$qRk" role="3clFbG">
                        <node concept="37vLTw" id="2j4CTjg$qLR" role="2Oq$k0">
                          <ref role="3cqZAo" node="2j4CTjgzoPB" resolve="candidates" />
                        </node>
                        <node concept="liA8E" id="2j4CTjg$qRl" role="2OqNvi">
                          <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
                          <node concept="37vLTw" id="2j4CTjg$qRm" role="37wK5m">
                            <ref role="3cqZAo" node="2j4CTjg$qLA" resolve="node" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="2j4CTjgzoPV" role="3cqZAp">
              <node concept="2OqwBi" id="2j4CTjgzpns" role="3clFbw">
                <node concept="37vLTw" id="2j4CTjgzp6U" role="2Oq$k0">
                  <ref role="3cqZAo" node="2j4CTjgzoPB" resolve="candidates" />
                </node>
                <node concept="liA8E" id="2j4CTjgzpnt" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~List.isEmpty()" resolve="isEmpty" />
                </node>
              </node>
              <node concept="3clFbS" id="2j4CTjgzoPY" role="3clFbx">
                <node concept="3N13vt" id="2j4CTjgzoPX" role="3cqZAp" />
              </node>
            </node>
            <node concept="3cpWs8" id="2j4CTjgzoQ0" role="3cqZAp">
              <node concept="3cpWsn" id="2j4CTjgzoPZ" role="3cpWs9">
                <property role="TrG5h" value="candidate" />
                <node concept="3uibUv" id="2j4CTjgzoQ1" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="2OqwBi" id="2j4CTjgzppK" role="33vP2m">
                  <node concept="37vLTw" id="2j4CTjgzp6Y" role="2Oq$k0">
                    <ref role="3cqZAo" node="2j4CTjgzoPB" resolve="candidates" />
                  </node>
                  <node concept="liA8E" id="2j4CTjgzppL" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                    <node concept="3cmrfG" id="2j4CTjgzppM" role="37wK5m">
                      <property role="3cmrfH" value="0" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="2j4CTjgzoQ4" role="3cqZAp">
              <node concept="37vLTw" id="2j4CTjgzoQ5" role="3clFbw">
                <ref role="3cqZAo" node="2j4CTjgzoPm" resolve="requireUniqueMatch" />
              </node>
              <node concept="3clFbS" id="2j4CTjgzoQ7" role="3clFbx">
                <node concept="3SKdUt" id="2j4CTjg_Ei_" role="3cqZAp">
                  <node concept="1PaTwC" id="2j4CTjg_EiA" role="1aUNEU">
                    <node concept="3oM_SD" id="2j4CTjg_EiC" role="1PaTwD">
                      <property role="3oM_SC" value="The" />
                    </node>
                    <node concept="3oM_SD" id="2j4CTjg_EiD" role="1PaTwD">
                      <property role="3oM_SC" value="key" />
                    </node>
                    <node concept="3oM_SD" id="2j4CTjg_EiE" role="1PaTwD">
                      <property role="3oM_SC" value="must" />
                    </node>
                    <node concept="3oM_SD" id="2j4CTjg_EiF" role="1PaTwD">
                      <property role="3oM_SC" value="occur" />
                    </node>
                    <node concept="3oM_SD" id="2j4CTjg_EiG" role="1PaTwD">
                      <property role="3oM_SC" value="exactly" />
                    </node>
                    <node concept="3oM_SD" id="2j4CTjg_EiH" role="1PaTwD">
                      <property role="3oM_SC" value="once" />
                    </node>
                    <node concept="3oM_SD" id="2j4CTjg_EiI" role="1PaTwD">
                      <property role="3oM_SC" value="among" />
                    </node>
                    <node concept="3oM_SD" id="2j4CTjg_EiJ" role="1PaTwD">
                      <property role="3oM_SC" value="unmatched" />
                    </node>
                    <node concept="3oM_SD" id="2j4CTjg_EiK" role="1PaTwD">
                      <property role="3oM_SC" value="nodes" />
                    </node>
                    <node concept="3oM_SD" id="2j4CTjg_EiL" role="1PaTwD">
                      <property role="3oM_SC" value="on" />
                    </node>
                    <node concept="3oM_SD" id="2j4CTjg_EiM" role="1PaTwD">
                      <property role="3oM_SC" value="each" />
                    </node>
                    <node concept="3oM_SD" id="2j4CTjg_EiN" role="1PaTwD">
                      <property role="3oM_SC" value="side." />
                    </node>
                  </node>
                </node>
                <node concept="3cpWs8" id="2j4CTjgzoQ9" role="3cqZAp">
                  <node concept="3cpWsn" id="2j4CTjgzoQ8" role="3cpWs9">
                    <property role="TrG5h" value="defaultMatches" />
                    <node concept="3cpWsb" id="2j4CTjgzoQa" role="1tU5fm" />
                    <node concept="2OqwBi" id="2j4CTjgzqed" role="33vP2m">
                      <node concept="2OqwBi" id="2j4CTjgzpXe" role="2Oq$k0">
                        <node concept="2OqwBi" id="2j4CTjgzpsk" role="2Oq$k0">
                          <node concept="37vLTw" id="2j4CTjgzp7j" role="2Oq$k0">
                            <ref role="3cqZAo" node="2j4CTjgzoPb" resolve="expected" />
                          </node>
                          <node concept="liA8E" id="2j4CTjgzpsl" role="2OqNvi">
                            <ref role="37wK5l" to="33ny:~Collection.stream()" resolve="stream" />
                          </node>
                        </node>
                        <node concept="liA8E" id="2j4CTjgzpXf" role="2OqNvi">
                          <ref role="37wK5l" to="1ctc:~Stream.filter(java.util.function.Predicate)" resolve="filter" />
                          <node concept="1bVj0M" id="2j4CTjgzpXg" role="37wK5m">
                            <node concept="37vLTG" id="2j4CTjgzpXh" role="1bW2Oz">
                              <property role="TrG5h" value="node" />
                              <node concept="3VYd8j" id="2j4CTjgzpXi" role="1tU5fm" />
                            </node>
                            <node concept="3clFbS" id="2j4CTjgzpXj" role="1bW5cS">
                              <node concept="3clFbF" id="2j4CTjgzpXk" role="3cqZAp">
                                <node concept="1Wc70l" id="2j4CTjgzpXl" role="3clFbG">
                                  <node concept="3fqX7Q" id="2j4CTjgzpXm" role="3uHU7B">
                                    <node concept="2OqwBi" id="2j4CTjgzpXn" role="3fr31v">
                                      <node concept="37vLTw" id="2j4CTjgzpXo" role="2Oq$k0">
                                        <ref role="3cqZAo" node="2j4CTjgzoPe" resolve="matches" />
                                      </node>
                                      <node concept="liA8E" id="2j4CTjgzpXp" role="2OqNvi">
                                        <ref role="37wK5l" to="33ny:~Map.containsKey(java.lang.Object)" resolve="containsKey" />
                                        <node concept="37vLTw" id="2j4CTjgzpXq" role="37wK5m">
                                          <ref role="3cqZAo" node="2j4CTjgzpXh" resolve="node" />
                                        </node>
                                      </node>
                                    </node>
                                  </node>
                                  <node concept="2OqwBi" id="2j4CTjgzpXr" role="3uHU7w">
                                    <node concept="37vLTw" id="2j4CTjgzpXs" role="2Oq$k0">
                                      <ref role="3cqZAo" node="2j4CTjgzoPi" resolve="equivalent" />
                                    </node>
                                    <node concept="liA8E" id="2j4CTjgzpXt" role="2OqNvi">
                                      <ref role="37wK5l" to="82uw:~BiPredicate.test(java.lang.Object,java.lang.Object)" resolve="test" />
                                      <node concept="37vLTw" id="2j4CTjgzpXu" role="37wK5m">
                                        <ref role="3cqZAo" node="2j4CTjgzoPZ" resolve="candidate" />
                                      </node>
                                      <node concept="37vLTw" id="2j4CTjgzpXv" role="37wK5m">
                                        <ref role="3cqZAo" node="2j4CTjgzpXh" resolve="node" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="liA8E" id="2j4CTjgzqee" role="2OqNvi">
                        <ref role="37wK5l" to="1ctc:~Stream.count()" resolve="count" />
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="3clFbJ" id="2j4CTjgzoQq" role="3cqZAp">
                  <node concept="22lmx$" id="2j4CTjgzoQr" role="3clFbw">
                    <node concept="3y3z36" id="2j4CTjgzoQs" role="3uHU7B">
                      <node concept="2OqwBi" id="2j4CTjgzpzp" role="3uHU7B">
                        <node concept="37vLTw" id="2j4CTjgzp7y" role="2Oq$k0">
                          <ref role="3cqZAo" node="2j4CTjgzoPB" resolve="candidates" />
                        </node>
                        <node concept="liA8E" id="2j4CTjgzpzq" role="2OqNvi">
                          <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                        </node>
                      </node>
                      <node concept="3cmrfG" id="2j4CTjgzoQu" role="3uHU7w">
                        <property role="3cmrfH" value="1" />
                      </node>
                    </node>
                    <node concept="3y3z36" id="2j4CTjgzoQv" role="3uHU7w">
                      <node concept="37vLTw" id="2j4CTjgzoQw" role="3uHU7B">
                        <ref role="3cqZAo" node="2j4CTjgzoQ8" resolve="defaultMatches" />
                      </node>
                      <node concept="3cmrfG" id="2j4CTjgzoQx" role="3uHU7w">
                        <property role="3cmrfH" value="1" />
                      </node>
                    </node>
                  </node>
                  <node concept="3clFbS" id="2j4CTjgzoQz" role="3clFbx">
                    <node concept="3N13vt" id="2j4CTjgzoQy" role="3cqZAp" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="2j4CTjgzoQ$" role="3cqZAp">
              <node concept="2OqwBi" id="2j4CTjgzpB9" role="3clFbG">
                <node concept="37vLTw" id="2j4CTjgzp7A" role="2Oq$k0">
                  <ref role="3cqZAo" node="2j4CTjgzoPe" resolve="matches" />
                </node>
                <node concept="liA8E" id="2j4CTjgzpBa" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~Map.put(java.lang.Object,java.lang.Object)" resolve="put" />
                  <node concept="37vLTw" id="2j4CTjgzpBb" role="37wK5m">
                    <ref role="3cqZAo" node="2j4CTjgzoQC" resolve="template" />
                  </node>
                  <node concept="37vLTw" id="2j4CTjgzpBc" role="37wK5m">
                    <ref role="3cqZAo" node="2j4CTjgzoPZ" resolve="candidate" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="2j4CTjg_s6X" role="3cqZAp">
              <node concept="2OqwBi" id="2j4CTjg_s9a" role="3clFbG">
                <node concept="37vLTw" id="2j4CTjg_s72" role="2Oq$k0">
                  <ref role="3cqZAo" node="2j4CTjgzoPx" resolve="matchedNodes" />
                </node>
                <node concept="liA8E" id="2j4CTjg_s9b" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~Set.add(java.lang.Object)" resolve="add" />
                  <node concept="37vLTw" id="2j4CTjg_s9c" role="37wK5m">
                    <ref role="3cqZAo" node="2j4CTjgzoPZ" resolve="candidate" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="2j4CTjgzoQG" role="1B3o_S" />
      <node concept="3cqZAl" id="2j4CTjgzoQH" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12Roh" role="jymVt">
      <property role="TrG5h" value="resetChildren" />
      <node concept="37vLTG" id="3x5dqQ12Roi" role="3clF46">
        <property role="TrG5h" value="script" />
        <node concept="3uibUv" id="3x5dqQ12Roj" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="37vLTG" id="3x5dqQ12Rok" role="3clF46">
        <property role="TrG5h" value="defaults" />
        <node concept="3uibUv" id="3x5dqQ12Rol" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="37vLTG" id="3x5dqQ12Rom" role="3clF46">
        <property role="TrG5h" value="role" />
        <node concept="3uibUv" id="3x5dqQ12Ron" role="1tU5fm">
          <ref role="3uigEE" to="c17a:~SContainmentLink" resolve="SContainmentLink" />
        </node>
      </node>
      <node concept="3clFbS" id="2j4CTjgzL0l" role="3clF47">
        <node concept="3cpWs8" id="2j4CTjgzKYi" role="3cqZAp">
          <node concept="3cpWsn" id="2j4CTjgzKYh" role="3cpWs9">
            <property role="TrG5h" value="current" />
            <node concept="3uibUv" id="2j4CTjgzKYj" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~List" resolve="List" />
              <node concept="3uibUv" id="2j4CTjgzKYk" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
            </node>
            <node concept="2YIFZM" id="2j4CTjgzL1$" role="33vP2m">
              <ref role="1Pybhc" to="18ew:~IterableUtil" resolve="IterableUtil" />
              <ref role="37wK5l" to="18ew:~IterableUtil.copyToList(java.lang.Iterable)" resolve="copyToList" />
              <node concept="2OqwBi" id="2j4CTjgzLgv" role="37wK5m">
                <node concept="37vLTw" id="2j4CTjgzL6c" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ12Roi" resolve="script" />
                </node>
                <node concept="liA8E" id="2j4CTjgzLgw" role="2OqNvi">
                  <ref role="37wK5l" to="mhbf:~SNode.getChildren(org.jetbrains.mps.openapi.language.SContainmentLink)" resolve="getChildren" />
                  <node concept="37vLTw" id="2j4CTjgzLgx" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12Rom" resolve="role" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="2j4CTjgzKYp" role="3cqZAp">
          <node concept="3cpWsn" id="2j4CTjgzKYo" role="3cpWs9">
            <property role="TrG5h" value="expected" />
            <node concept="3uibUv" id="2j4CTjgzKYq" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~List" resolve="List" />
              <node concept="3uibUv" id="2j4CTjgzKYr" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
            </node>
            <node concept="2YIFZM" id="2j4CTjgzL1D" role="33vP2m">
              <ref role="1Pybhc" to="18ew:~IterableUtil" resolve="IterableUtil" />
              <ref role="37wK5l" to="18ew:~IterableUtil.copyToList(java.lang.Iterable)" resolve="copyToList" />
              <node concept="2OqwBi" id="2j4CTjgzLgF" role="37wK5m">
                <node concept="37vLTw" id="2j4CTjgzL6h" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ12Rok" resolve="defaults" />
                </node>
                <node concept="liA8E" id="2j4CTjgzLgG" role="2OqNvi">
                  <ref role="37wK5l" to="mhbf:~SNode.getChildren(org.jetbrains.mps.openapi.language.SContainmentLink)" resolve="getChildren" />
                  <node concept="37vLTw" id="2j4CTjgzLgH" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12Rom" resolve="role" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="2j4CTjgzKYw" role="3cqZAp">
          <node concept="3cpWsn" id="2j4CTjgzKYv" role="3cpWs9">
            <property role="TrG5h" value="matches" />
            <node concept="3uibUv" id="2j4CTjgzKYx" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~Map" resolve="Map" />
              <node concept="3uibUv" id="2j4CTjgzKYy" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
              <node concept="3uibUv" id="2j4CTjgzKYz" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
            </node>
            <node concept="2ShNRf" id="2j4CTjgzL1G" role="33vP2m">
              <node concept="1pGfFk" id="2j4CTjgzL1K" role="2ShVmc">
                <property role="373rjd" value="true" />
                <ref role="37wK5l" to="33ny:~HashMap.&lt;init&gt;()" resolve="HashMap" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="2j4CTjgzKY_" role="3cqZAp">
          <node concept="1rXfSq" id="2j4CTjgzKYA" role="3clFbG">
            <ref role="37wK5l" node="2j4CTjgzoP7" resolve="matchUnmatched" />
            <node concept="37vLTw" id="2j4CTjgzKYB" role="37wK5m">
              <ref role="3cqZAo" node="2j4CTjgzKYh" resolve="current" />
            </node>
            <node concept="37vLTw" id="2j4CTjgzKYC" role="37wK5m">
              <ref role="3cqZAo" node="2j4CTjgzKYo" resolve="expected" />
            </node>
            <node concept="37vLTw" id="2j4CTjgzKYD" role="37wK5m">
              <ref role="3cqZAo" node="2j4CTjgzKYv" resolve="matches" />
            </node>
            <node concept="2ShNRf" id="2j4CTjgzL1L" role="37wK5m">
              <node concept="1pGfFk" id="2j4CTjgzL1N" role="2ShVmc">
                <ref role="37wK5l" to="w1kc:~SNodeMatcher.&lt;init&gt;()" resolve="SNodeMatcher" />
              </node>
            </node>
            <node concept="3clFbT" id="2j4CTjgzKYF" role="37wK5m" />
          </node>
        </node>
        <node concept="3clFbF" id="2j4CTjgzKYG" role="3cqZAp">
          <node concept="1rXfSq" id="2j4CTjgzKYH" role="3clFbG">
            <ref role="37wK5l" node="2j4CTjgzoP7" resolve="matchUnmatched" />
            <node concept="37vLTw" id="2j4CTjgzKYI" role="37wK5m">
              <ref role="3cqZAo" node="2j4CTjgzKYh" resolve="current" />
            </node>
            <node concept="37vLTw" id="2j4CTjgzKYJ" role="37wK5m">
              <ref role="3cqZAo" node="2j4CTjgzKYo" resolve="expected" />
            </node>
            <node concept="37vLTw" id="2j4CTjgzKYK" role="37wK5m">
              <ref role="3cqZAo" node="2j4CTjgzKYv" resolve="matches" />
            </node>
            <node concept="1rXfSq" id="2j4CTjgzKYL" role="37wK5m">
              <ref role="37wK5l" node="2j4CTjgzoNY" resolve="matchingExcept" />
              <node concept="37vLTw" id="2j4CTjgzKYM" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12hfp" resolve="COMMENTED" />
              </node>
            </node>
            <node concept="3clFbT" id="2j4CTjgzKYN" role="37wK5m" />
          </node>
        </node>
        <node concept="3cpWs8" id="2j4CTjgzKYP" role="3cqZAp">
          <node concept="3cpWsn" id="2j4CTjgzKYO" role="3cpWs9">
            <property role="TrG5h" value="sameOption" />
            <node concept="3uibUv" id="2j4CTjgzKYQ" role="1tU5fm">
              <ref role="3uigEE" to="w1kc:~SNodeMatcher" resolve="SNodeMatcher" />
            </node>
            <node concept="1rXfSq" id="2j4CTjgzKYR" role="33vP2m">
              <ref role="37wK5l" node="2j4CTjgzoNY" resolve="matchingExcept" />
              <node concept="37vLTw" id="2j4CTjgzKYS" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12hfl" resolve="OPTIONS" />
              </node>
              <node concept="37vLTw" id="2j4CTjgzKYT" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12hfp" resolve="COMMENTED" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="2j4CTjgzKYU" role="3cqZAp">
          <node concept="1rXfSq" id="2j4CTjgzKYV" role="3clFbG">
            <ref role="37wK5l" node="2j4CTjgzoP7" resolve="matchUnmatched" />
            <node concept="37vLTw" id="2j4CTjgzKYW" role="37wK5m">
              <ref role="3cqZAo" node="2j4CTjgzKYh" resolve="current" />
            </node>
            <node concept="37vLTw" id="2j4CTjgzKYX" role="37wK5m">
              <ref role="3cqZAo" node="2j4CTjgzKYo" resolve="expected" />
            </node>
            <node concept="37vLTw" id="2j4CTjgzKYY" role="37wK5m">
              <ref role="3cqZAo" node="2j4CTjgzKYv" resolve="matches" />
            </node>
            <node concept="1bVj0M" id="2j4CTjgzKYZ" role="37wK5m">
              <node concept="37vLTG" id="2j4CTjgzKZ0" role="1bW2Oz">
                <property role="TrG5h" value="left" />
                <node concept="3VYd8j" id="2j4CTjgzKZ1" role="1tU5fm" />
              </node>
              <node concept="37vLTG" id="2j4CTjgzKZ2" role="1bW2Oz">
                <property role="TrG5h" value="right" />
                <node concept="3VYd8j" id="2j4CTjgzKZ3" role="1tU5fm" />
              </node>
              <node concept="3clFbS" id="2j4CTjgzKZc" role="1bW5cS">
                <node concept="3clFbF" id="2j4CTjgzKZ4" role="3cqZAp">
                  <node concept="1Wc70l" id="2j4CTjgzKZ5" role="3clFbG">
                    <node concept="1rXfSq" id="2j4CTjgzKZ6" role="3uHU7B">
                      <ref role="37wK5l" node="2j4CTjgzoOz" resolve="sameVmOptionKey" />
                      <node concept="37vLTw" id="2j4CTjgzKZ7" role="37wK5m">
                        <ref role="3cqZAo" node="2j4CTjgzKZ0" resolve="left" />
                      </node>
                      <node concept="37vLTw" id="2j4CTjgzKZ8" role="37wK5m">
                        <ref role="3cqZAo" node="2j4CTjgzKZ2" resolve="right" />
                      </node>
                    </node>
                    <node concept="2OqwBi" id="2j4CTjgzL6F" role="3uHU7w">
                      <node concept="37vLTw" id="2j4CTjgzL1Q" role="2Oq$k0">
                        <ref role="3cqZAo" node="2j4CTjgzKYO" resolve="sameOption" />
                      </node>
                      <node concept="liA8E" id="2j4CTjgzL6G" role="2OqNvi">
                        <ref role="37wK5l" to="w1kc:~SNodeMatcher.match(org.jetbrains.mps.openapi.model.SNode,org.jetbrains.mps.openapi.model.SNode)" resolve="match" />
                        <node concept="37vLTw" id="2j4CTjgzL6H" role="37wK5m">
                          <ref role="3cqZAo" node="2j4CTjgzKZ0" resolve="left" />
                        </node>
                        <node concept="37vLTw" id="2j4CTjgzL6I" role="37wK5m">
                          <ref role="3cqZAo" node="2j4CTjgzKZ2" resolve="right" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbT" id="2j4CTjgzKZd" role="37wK5m">
              <property role="3clFbU" value="true" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="2j4CTjgzKZf" role="3cqZAp">
          <node concept="3cpWsn" id="2j4CTjgzKZe" role="3cpWs9">
            <property role="TrG5h" value="result" />
            <node concept="3uibUv" id="2j4CTjgzKZg" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~List" resolve="List" />
              <node concept="3uibUv" id="2j4CTjgzKZh" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
            </node>
            <node concept="2ShNRf" id="2j4CTjgzL1U" role="33vP2m">
              <node concept="1pGfFk" id="2j4CTjgzL1Z" role="2ShVmc">
                <property role="373rjd" value="true" />
                <ref role="37wK5l" to="33ny:~ArrayList.&lt;init&gt;()" resolve="ArrayList" />
              </node>
            </node>
          </node>
        </node>
        <node concept="1DcWWT" id="2j4CTjgzKZj" role="3cqZAp">
          <node concept="37vLTw" id="2j4CTjgzKZV" role="1DdaDG">
            <ref role="3cqZAo" node="2j4CTjgzKYo" resolve="expected" />
          </node>
          <node concept="3cpWsn" id="2j4CTjgzKZS" role="1Duv9x">
            <property role="TrG5h" value="template" />
            <node concept="3uibUv" id="2j4CTjgzKZU" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
          </node>
          <node concept="3clFbS" id="2j4CTjgzKZl" role="2LFqv$">
            <node concept="3cpWs8" id="2j4CTjgzKZn" role="3cqZAp">
              <node concept="3cpWsn" id="2j4CTjgzKZm" role="3cpWs9">
                <property role="TrG5h" value="child" />
                <node concept="3uibUv" id="2j4CTjgzKZo" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="2OqwBi" id="2j4CTjgzLau" role="33vP2m">
                  <node concept="37vLTw" id="2j4CTjgzL22" role="2Oq$k0">
                    <ref role="3cqZAo" node="2j4CTjgzKYv" resolve="matches" />
                  </node>
                  <node concept="liA8E" id="2j4CTjgzLav" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~Map.get(java.lang.Object)" resolve="get" />
                    <node concept="37vLTw" id="2j4CTjgzLaw" role="37wK5m">
                      <ref role="3cqZAo" node="2j4CTjgzKZS" resolve="template" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="2j4CTjgzKZr" role="3cqZAp">
              <node concept="3clFbC" id="2j4CTjgzKZs" role="3clFbw">
                <node concept="37vLTw" id="2j4CTjgzKZt" role="3uHU7B">
                  <ref role="3cqZAo" node="2j4CTjgzKZm" resolve="child" />
                </node>
                <node concept="10Nm6u" id="2j4CTjgzKZu" role="3uHU7w" />
              </node>
              <node concept="3clFbS" id="2j4CTjgzKZ$" role="3clFbx">
                <node concept="3clFbF" id="2j4CTjgzKZv" role="3cqZAp">
                  <node concept="37vLTI" id="2j4CTjgzKZw" role="3clFbG">
                    <node concept="37vLTw" id="2j4CTjgzKZx" role="37vLTJ">
                      <ref role="3cqZAo" node="2j4CTjgzKZm" resolve="child" />
                    </node>
                    <node concept="2YIFZM" id="2j4CTjgzL5p" role="37vLTx">
                      <ref role="1Pybhc" to="i51s:~SNodeOperations" resolve="SNodeOperations" />
                      <ref role="37wK5l" to="i51s:~SNodeOperations.copyNode(org.jetbrains.mps.openapi.model.SNode)" resolve="copyNode" />
                      <node concept="37vLTw" id="2j4CTjgzL5q" role="37wK5m">
                        <ref role="3cqZAo" node="2j4CTjgzKZS" resolve="template" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3eNFk2" id="2j4CTjgAalQ" role="3eNLev">
                <node concept="2OqwBi" id="2j4CTjgzLk8" role="3eO9$A">
                  <node concept="2OqwBi" id="2j4CTjgzLaN" role="2Oq$k0">
                    <node concept="37vLTw" id="2j4CTjgzL5_" role="2Oq$k0">
                      <ref role="3cqZAo" node="2j4CTjgzKZm" resolve="child" />
                    </node>
                    <node concept="liA8E" id="2j4CTjgzLaO" role="2OqNvi">
                      <ref role="37wK5l" to="mhbf:~SNode.getConcept()" resolve="getConcept" />
                    </node>
                  </node>
                  <node concept="liA8E" id="2j4CTjgzLk9" role="2OqNvi">
                    <ref role="37wK5l" to="wyt6:~Object.equals(java.lang.Object)" resolve="equals" />
                    <node concept="37vLTw" id="2j4CTjgzLka" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12hft" resolve="SIMPLE_VM_OPTION" />
                    </node>
                  </node>
                </node>
                <node concept="3clFbS" id="2j4CTjgzKZE" role="3eOfB_">
                  <node concept="3clFbF" id="2j4CTjgzKZF" role="3cqZAp">
                    <node concept="2OqwBi" id="2j4CTjgzLaZ" role="3clFbG">
                      <node concept="37vLTw" id="2j4CTjgzL5D" role="2Oq$k0">
                        <ref role="3cqZAo" node="2j4CTjgzKZm" resolve="child" />
                      </node>
                      <node concept="liA8E" id="2j4CTjgzLb0" role="2OqNvi">
                        <ref role="37wK5l" to="mhbf:~SNode.setProperty(org.jetbrains.mps.openapi.language.SProperty,java.lang.String)" resolve="setProperty" />
                        <node concept="37vLTw" id="2j4CTjgzLb1" role="37wK5m">
                          <ref role="3cqZAo" node="3x5dqQ12hfl" resolve="OPTIONS" />
                        </node>
                        <node concept="2OqwBi" id="2j4CTjgzLku" role="37wK5m">
                          <node concept="37vLTw" id="2j4CTjgzLkd" role="2Oq$k0">
                            <ref role="3cqZAo" node="2j4CTjgzKZS" resolve="template" />
                          </node>
                          <node concept="liA8E" id="2j4CTjgzLkv" role="2OqNvi">
                            <ref role="37wK5l" to="mhbf:~SNode.getProperty(org.jetbrains.mps.openapi.language.SProperty)" resolve="getProperty" />
                            <node concept="37vLTw" id="2j4CTjgzLkw" role="37wK5m">
                              <ref role="3cqZAo" node="3x5dqQ12hfl" resolve="OPTIONS" />
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="3clFbF" id="2j4CTjgzKZK" role="3cqZAp">
                    <node concept="2OqwBi" id="2j4CTjgzLbe" role="3clFbG">
                      <node concept="37vLTw" id="2j4CTjgzL5K" role="2Oq$k0">
                        <ref role="3cqZAo" node="2j4CTjgzKZm" resolve="child" />
                      </node>
                      <node concept="liA8E" id="2j4CTjgzLbf" role="2OqNvi">
                        <ref role="37wK5l" to="mhbf:~SNode.setProperty(org.jetbrains.mps.openapi.language.SProperty,java.lang.String)" resolve="setProperty" />
                        <node concept="37vLTw" id="2j4CTjgzLbg" role="37wK5m">
                          <ref role="3cqZAo" node="3x5dqQ12hfp" resolve="COMMENTED" />
                        </node>
                        <node concept="2OqwBi" id="2j4CTjgzLkE" role="37wK5m">
                          <node concept="37vLTw" id="2j4CTjgzLki" role="2Oq$k0">
                            <ref role="3cqZAo" node="2j4CTjgzKZS" resolve="template" />
                          </node>
                          <node concept="liA8E" id="2j4CTjgzLkF" role="2OqNvi">
                            <ref role="37wK5l" to="mhbf:~SNode.getProperty(org.jetbrains.mps.openapi.language.SProperty)" resolve="getProperty" />
                            <node concept="37vLTw" id="2j4CTjgzLkG" role="37wK5m">
                              <ref role="3cqZAo" node="3x5dqQ12hfp" resolve="COMMENTED" />
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="2j4CTjgzKZP" role="3cqZAp">
              <node concept="2OqwBi" id="2j4CTjgzLd_" role="3clFbG">
                <node concept="37vLTw" id="2j4CTjgzL5R" role="2Oq$k0">
                  <ref role="3cqZAo" node="2j4CTjgzKZe" resolve="result" />
                </node>
                <node concept="liA8E" id="2j4CTjgzLdA" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
                  <node concept="37vLTw" id="2j4CTjgzLdB" role="37wK5m">
                    <ref role="3cqZAo" node="2j4CTjgzKZm" resolve="child" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="2j4CTjgzKZW" role="3cqZAp">
          <node concept="3fqX7Q" id="2j4CTjgzKZX" role="3clFbw">
            <node concept="2OqwBi" id="2j4CTjgzLfU" role="3fr31v">
              <node concept="37vLTw" id="2j4CTjgzL5W" role="2Oq$k0">
                <ref role="3cqZAo" node="2j4CTjgzKYh" resolve="current" />
              </node>
              <node concept="liA8E" id="2j4CTjgzLfV" role="2OqNvi">
                <ref role="37wK5l" to="33ny:~List.equals(java.lang.Object)" resolve="equals" />
                <node concept="37vLTw" id="2j4CTjgzLfW" role="37wK5m">
                  <ref role="3cqZAo" node="2j4CTjgzKZe" resolve="result" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="2j4CTjgzL01" role="3clFbx">
            <node concept="1DcWWT" id="2j4CTjgzL02" role="3cqZAp">
              <node concept="37vLTw" id="2j4CTjgzL0a" role="1DdaDG">
                <ref role="3cqZAo" node="2j4CTjgzKYh" resolve="current" />
              </node>
              <node concept="3cpWsn" id="2j4CTjgzL07" role="1Duv9x">
                <property role="TrG5h" value="child" />
                <node concept="3uibUv" id="2j4CTjgzL09" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
              </node>
              <node concept="3clFbS" id="2j4CTjgzL06" role="2LFqv$">
                <node concept="3clFbF" id="2j4CTjgzL03" role="3cqZAp">
                  <node concept="2OqwBi" id="2j4CTjgzLg6" role="3clFbG">
                    <node concept="37vLTw" id="2j4CTjgzL61" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ12Roi" resolve="script" />
                    </node>
                    <node concept="liA8E" id="2j4CTjgzLg7" role="2OqNvi">
                      <ref role="37wK5l" to="mhbf:~SNode.removeChild(org.jetbrains.mps.openapi.model.SNode)" resolve="removeChild" />
                      <node concept="37vLTw" id="2j4CTjgzLg8" role="37wK5m">
                        <ref role="3cqZAo" node="2j4CTjgzL07" resolve="child" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="1DcWWT" id="2j4CTjgzL0b" role="3cqZAp">
              <node concept="37vLTw" id="2j4CTjgzL0k" role="1DdaDG">
                <ref role="3cqZAo" node="2j4CTjgzKZe" resolve="result" />
              </node>
              <node concept="3cpWsn" id="2j4CTjgzL0h" role="1Duv9x">
                <property role="TrG5h" value="child" />
                <node concept="3uibUv" id="2j4CTjgzL0j" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
              </node>
              <node concept="3clFbS" id="2j4CTjgzL0g" role="2LFqv$">
                <node concept="3clFbF" id="2j4CTjgzL0c" role="3cqZAp">
                  <node concept="2OqwBi" id="2j4CTjgzLgi" role="3clFbG">
                    <node concept="37vLTw" id="2j4CTjgzL66" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ12Roi" resolve="script" />
                    </node>
                    <node concept="liA8E" id="2j4CTjgzLgj" role="2OqNvi">
                      <ref role="37wK5l" to="mhbf:~SNode.addChild(org.jetbrains.mps.openapi.language.SContainmentLink,org.jetbrains.mps.openapi.model.SNode)" resolve="addChild" />
                      <node concept="37vLTw" id="2j4CTjgzLgk" role="37wK5m">
                        <ref role="3cqZAo" node="3x5dqQ12Rom" resolve="role" />
                      </node>
                      <node concept="37vLTw" id="2j4CTjgzLgl" role="37wK5m">
                        <ref role="3cqZAo" node="2j4CTjgzL0h" resolve="child" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12Rsc" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12Rsd" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12Rse" role="jymVt">
      <property role="TrG5h" value="reset" />
      <node concept="37vLTG" id="3x5dqQ12Rsf" role="3clF46">
        <property role="TrG5h" value="script" />
        <node concept="3uibUv" id="3x5dqQ12Rsg" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="37vLTG" id="3x5dqQ12Rsh" role="3clF46">
        <property role="TrG5h" value="defaults" />
        <node concept="3uibUv" id="3x5dqQ12Rsi" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="3clFbS" id="3x5dqQ12Rsj" role="3clF47">
        <node concept="3clFbF" id="3x5dqQ12Rsk" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12Rsl" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12Roh" resolve="resetChildren" />
            <node concept="37vLTw" id="3x5dqQ12Rsm" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12Rsf" resolve="script" />
            </node>
            <node concept="37vLTw" id="3x5dqQ12Rsn" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12Rsh" resolve="defaults" />
            </node>
            <node concept="359W_D" id="3x5dqQ13imi" role="37wK5m">
              <ref role="359W_E" to="s7om:3nFPImNgRk8" resolve="MpsStartupScript" />
              <ref role="359W_F" to="s7om:3nFPImNgRsC" resolve="bootClasspath" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12Rsp" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12Rsq" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12Roh" resolve="resetChildren" />
            <node concept="37vLTw" id="3x5dqQ12Rsr" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12Rsf" resolve="script" />
            </node>
            <node concept="37vLTw" id="3x5dqQ12Rss" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12Rsh" resolve="defaults" />
            </node>
            <node concept="359W_D" id="3x5dqQ13lWQ" role="37wK5m">
              <ref role="359W_E" to="s7om:3nFPImNgRk8" resolve="MpsStartupScript" />
              <ref role="359W_F" to="s7om:7mPGpETqNW1" resolve="extBootClasspath" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12Rsu" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12Rsv" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12Roh" resolve="resetChildren" />
            <node concept="37vLTw" id="3x5dqQ12Rsw" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12Rsf" resolve="script" />
            </node>
            <node concept="37vLTw" id="3x5dqQ12Rsx" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12Rsh" resolve="defaults" />
            </node>
            <node concept="359W_D" id="3x5dqQ13oHF" role="37wK5m">
              <ref role="359W_E" to="s7om:3nFPImNgRk8" resolve="MpsStartupScript" />
              <ref role="359W_F" to="s7om:2lwFGYOQzXr" resolve="vmOptions64" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12Rsz" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12Rs$" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12Roh" resolve="resetChildren" />
            <node concept="37vLTw" id="3x5dqQ12Rs_" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12Rsf" resolve="script" />
            </node>
            <node concept="37vLTw" id="3x5dqQ12RsA" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12Rsh" resolve="defaults" />
            </node>
            <node concept="359W_D" id="3x5dqQ13ruu" role="37wK5m">
              <ref role="359W_E" to="s7om:3nFPImNgRk8" resolve="MpsStartupScript" />
              <ref role="359W_F" to="s7om:7mPGpETBx32" resolve="additionalJvmOptions" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="3x5dqQ12RsC" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12RsD" role="3clF45" />
    </node>
  </node>
</model>

