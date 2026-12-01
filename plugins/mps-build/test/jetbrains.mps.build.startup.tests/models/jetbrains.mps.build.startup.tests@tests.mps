<?xml version="1.0" encoding="UTF-8"?>
<model ref="r:3830216f-989d-43e5-84c9-ce34d169c1d7(jetbrains.mps.build.startup.tests@tests)">
  <persistence version="9" />
  <languages>
    <use id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage" version="12" />
    <use id="8585453e-6bfb-4d80-98de-b16074f1d86c" name="jetbrains.mps.lang.test" version="6" />
    <use id="7866978e-a0f0-4cc7-81bc-4d213d9375e1" name="jetbrains.mps.lang.smodel" version="19" />
    <use id="d5033cee-f632-44b6-b308-89d4fbde34ff" name="jetbrains.mps.build.startup" version="0" />
    <use id="fd392034-7849-419d-9071-12563d152375" name="jetbrains.mps.baseLanguage.closures" version="0" />
  </languages>
  <imports>
    <import index="mhbf" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.model(MPS.OpenAPI/)" />
    <import index="c17a" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.language(MPS.OpenAPI/)" />
    <import index="33ny" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util(JDK/)" />
    <import index="wyt6" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.lang(JDK/)" />
    <import index="ovkb" ref="r:0557cc4d-c1b6-4dcc-b443-b6bca6a7a6f6(jetbrains.mps.build.startup.util)" />
    <import index="s7om" ref="r:a930f08c-5447-4203-8f2e-507bb76fab12(jetbrains.mps.build.startup.structure)" />
    <import index="101" ref="r:32b77a59-6076-4ea4-979f-a2460bd5c1aa(jetbrains.mps.build.startup.intentions)" />
    <import index="khy5" ref="r:6782bec3-b6b2-41c7-b127-59558bac4a8c(jetbrains.mps.build.startup.defaults)" />
    <import index="w1kc" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel(MPS.Core/)" />
    <import index="rjhg" ref="49808fad-9d41-4b96-83fa-9231640f6b2b/java:org.junit(JUnit/)" />
    <import index="exr9" ref="1ed103c3-3aa6-49b7-9c21-6765ee11f224/java:jetbrains.mps.nodeEditor(MPS.Editor/)" />
    <import index="dxuu" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:javax.swing(JDK/)" />
    <import index="i51s" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.lang.smodel.generator.smodelAdapter(MPS.Core/)" />
    <import index="lui2" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.module(MPS.OpenAPI/)" />
  </imports>
  <registry>
    <language id="8585453e-6bfb-4d80-98de-b16074f1d86c" name="jetbrains.mps.lang.test">
      <concept id="592868908271422361" name="jetbrains.mps.lang.test.structure.IsIntentionApplicableExpression" flags="ng" index="2bRw2S">
        <reference id="592868908271422362" name="intention" index="2bRw2V" />
      </concept>
      <concept id="1229187653856" name="jetbrains.mps.lang.test.structure.EditorTestCase" flags="lg" index="LiM7Y">
        <property id="1883175908513350760" name="description" index="3YCmrE" />
        <child id="3143335925185262946" name="testNodeBefore" index="25YQCW" />
        <child id="1229187755283" name="code" index="LjaKd" />
      </concept>
      <concept id="1229194968594" name="jetbrains.mps.lang.test.structure.AnonymousCellAnnotation" flags="ng" index="LIFWc">
        <property id="1229194968595" name="cellId" index="LIFWd" />
      </concept>
      <concept id="5773579205429866751" name="jetbrains.mps.lang.test.structure.EditorComponentExpression" flags="nn" index="369mXd" />
      <concept id="1216913645126" name="jetbrains.mps.lang.test.structure.NodesTestCase" flags="lg" index="1lH9Xt">
        <property id="2616911529524314943" name="accessMode" index="3DII0k" />
        <child id="1217501895093" name="testMethods" index="1SL9yI" />
      </concept>
      <concept id="1216989428737" name="jetbrains.mps.lang.test.structure.TestNode" flags="ng" index="1qefOq">
        <child id="1216989461394" name="nodeToCheck" index="1qenE9" />
      </concept>
      <concept id="1225978065297" name="jetbrains.mps.lang.test.structure.SimpleNodeTest" flags="ng" index="1LZb2c" />
      <concept id="1225989773458" name="jetbrains.mps.lang.test.structure.InvokeIntentionStatement" flags="nn" index="1MFPAf">
        <reference id="1225989811227" name="intention" index="1MFYO6" />
      </concept>
    </language>
    <language id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage">
      <concept id="1080223426719" name="jetbrains.mps.baseLanguage.structure.OrExpression" flags="nn" index="22lmx$" />
      <concept id="1082485599095" name="jetbrains.mps.baseLanguage.structure.BlockStatement" flags="nn" index="9aQIb">
        <child id="1082485599096" name="statements" index="9aQI4" />
      </concept>
      <concept id="1215693861676" name="jetbrains.mps.baseLanguage.structure.BaseAssignmentExpression" flags="nn" index="d038R">
        <child id="1068498886297" name="rValue" index="37vLTx" />
        <child id="1068498886295" name="lValue" index="37vLTJ" />
      </concept>
      <concept id="1153422105332" name="jetbrains.mps.baseLanguage.structure.RemExpression" flags="nn" index="2dk9JS" />
      <concept id="1202948039474" name="jetbrains.mps.baseLanguage.structure.InstanceMethodCallOperation" flags="nn" index="liA8E" />
      <concept id="1239714755177" name="jetbrains.mps.baseLanguage.structure.AbstractUnaryNumberOperation" flags="nn" index="2$Kvd9">
        <child id="1239714902950" name="expression" index="2$L3a6" />
      </concept>
      <concept id="1173175405605" name="jetbrains.mps.baseLanguage.structure.ArrayAccessExpression" flags="nn" index="AH0OO">
        <child id="1173175577737" name="index" index="AHEQo" />
        <child id="1173175590490" name="array" index="AHHXb" />
      </concept>
      <concept id="1188220165133" name="jetbrains.mps.baseLanguage.structure.ArrayLiteral" flags="nn" index="2BsdOp">
        <child id="1188220173759" name="item" index="2BsfMF" />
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
      <concept id="1070475926800" name="jetbrains.mps.baseLanguage.structure.StringLiteral" flags="nn" index="Xl_RD">
        <property id="1070475926801" name="value" index="Xl_RC" />
      </concept>
      <concept id="1081236700938" name="jetbrains.mps.baseLanguage.structure.StaticMethodDeclaration" flags="ig" index="2YIFZL" />
      <concept id="1081236700937" name="jetbrains.mps.baseLanguage.structure.StaticMethodCall" flags="nn" index="2YIFZM">
        <reference id="1144433194310" name="classConcept" index="1Pybhc" />
      </concept>
      <concept id="1164991038168" name="jetbrains.mps.baseLanguage.structure.ThrowStatement" flags="nn" index="YS8fn">
        <child id="1164991057263" name="throwable" index="YScLw" />
      </concept>
      <concept id="1070534370425" name="jetbrains.mps.baseLanguage.structure.IntegerType" flags="in" index="10Oyi0" />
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
        <child id="1164879685961" name="throwsItem" index="Sfmx6" />
        <child id="1068580123133" name="returnType" index="3clF45" />
        <child id="1068580123134" name="parameter" index="3clF46" />
        <child id="1068580123135" name="body" index="3clF47" />
      </concept>
      <concept id="1068580123152" name="jetbrains.mps.baseLanguage.structure.EqualsExpression" flags="nn" index="3clFbC" />
      <concept id="1068580123155" name="jetbrains.mps.baseLanguage.structure.ExpressionStatement" flags="nn" index="3clFbF">
        <child id="1068580123156" name="expression" index="3clFbG" />
      </concept>
      <concept id="1068580123159" name="jetbrains.mps.baseLanguage.structure.IfStatement" flags="nn" index="3clFbJ">
        <child id="1082485599094" name="ifFalseStatement" index="9aQIa" />
        <child id="1068580123160" name="condition" index="3clFbw" />
        <child id="1068580123161" name="ifTrue" index="3clFbx" />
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
      <concept id="1068581242863" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclaration" flags="nr" index="3cpWsn" />
      <concept id="1068581517677" name="jetbrains.mps.baseLanguage.structure.VoidType" flags="in" index="3cqZAl" />
      <concept id="1079359253375" name="jetbrains.mps.baseLanguage.structure.ParenthesizedExpression" flags="nn" index="1eOMI4">
        <child id="1079359253376" name="expression" index="1eOMHV" />
      </concept>
      <concept id="1081506773034" name="jetbrains.mps.baseLanguage.structure.LessThanExpression" flags="nn" index="3eOVzh" />
      <concept id="1081516740877" name="jetbrains.mps.baseLanguage.structure.NotExpression" flags="nn" index="3fqX7Q">
        <child id="1081516765348" name="expression" index="3fr31v" />
      </concept>
      <concept id="1154542696413" name="jetbrains.mps.baseLanguage.structure.ArrayCreatorWithInitializer" flags="nn" index="3g6Rrh">
        <child id="1154542793668" name="componentType" index="3g7fb8" />
        <child id="1154542803372" name="initValue" index="3g7hyw" />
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
      <concept id="1214918800624" name="jetbrains.mps.baseLanguage.structure.PostfixIncrementExpression" flags="nn" index="3uNrnE" />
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
      <concept id="1144231330558" name="jetbrains.mps.baseLanguage.structure.ForStatement" flags="nn" index="1Dw8fO">
        <child id="1144231399730" name="condition" index="1Dwp0S" />
        <child id="1144231408325" name="iteration" index="1Dwrff" />
      </concept>
      <concept id="1208890769693" name="jetbrains.mps.baseLanguage.structure.ArrayLengthOperation" flags="nn" index="1Rwk04" />
      <concept id="1146644602865" name="jetbrains.mps.baseLanguage.structure.PublicVisibility" flags="nn" index="3Tm1VV" />
      <concept id="1146644623116" name="jetbrains.mps.baseLanguage.structure.PrivateVisibility" flags="nn" index="3Tm6S6" />
      <concept id="1080120340718" name="jetbrains.mps.baseLanguage.structure.AndExpression" flags="nn" index="1Wc70l" />
    </language>
    <language id="fd392034-7849-419d-9071-12563d152375" name="jetbrains.mps.baseLanguage.closures">
      <concept id="1199569711397" name="jetbrains.mps.baseLanguage.closures.structure.ClosureLiteral" flags="nn" index="1bVj0M">
        <child id="1199569916463" name="body" index="1bW5cS" />
      </concept>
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
      <concept id="1180636770613" name="jetbrains.mps.lang.smodel.structure.SNodeCreator" flags="nn" index="3zrR0B">
        <child id="1180636770616" name="createdType" index="3zrR0E" />
      </concept>
      <concept id="1138055754698" name="jetbrains.mps.lang.smodel.structure.SNodeType" flags="in" index="3Tqbb2">
        <reference id="1138405853777" name="concept" index="ehGHo" />
      </concept>
    </language>
    <language id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core">
      <concept id="1133920641626" name="jetbrains.mps.lang.core.structure.BaseConcept" flags="ng" index="2VYdi">
        <child id="5169995583184591170" name="smodelAttribute" index="lGtFl" />
      </concept>
      <concept id="1169194658468" name="jetbrains.mps.lang.core.structure.INamedConcept" flags="ngI" index="TrEIO">
        <property id="1169194664001" name="name" index="TrG5h" />
      </concept>
    </language>
    <language id="d5033cee-f632-44b6-b308-89d4fbde34ff" name="jetbrains.mps.build.startup">
      <concept id="3885435385580582152" name="jetbrains.mps.build.startup.structure.MpsStartupScript" flags="ng" index="26EafH" />
    </language>
  </registry>
  <node concept="312cEu" id="3x5dqQ12kdq">
    <property role="TrG5h" value="StartupResetTestSupport" />
    <node concept="3Tm1VV" id="3x5dqQ12kdr" role="1B3o_S" />
    <node concept="2YIFZL" id="3x5dqQ12kdu" role="jymVt">
      <property role="TrG5h" value="script" />
      <node concept="3clFbS" id="3x5dqQ12kdy" role="3clF47">
        <node concept="3cpWs6" id="3x5dqQ12kdY" role="3cqZAp">
          <node concept="2ShNRf" id="3x5dqQ13Hd7" role="3cqZAk">
            <node concept="3zrR0B" id="3x5dqQ13Hd8" role="2ShVmc">
              <node concept="3Tqbb2" id="3x5dqQ13Hd9" role="3zrR0E">
                <ref role="ehGHo" to="s7om:3nFPImNgRk8" resolve="MpsStartupScript" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12ke1" role="1B3o_S" />
      <node concept="3uibUv" id="3x5dqQ12ke2" role="3clF45">
        <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
      </node>
    </node>
    <node concept="2YIFZL" id="3x5dqQ12ke3" role="jymVt">
      <property role="TrG5h" value="role" />
      <node concept="37vLTG" id="3x5dqQ12ke4" role="3clF46">
        <property role="TrG5h" value="name" />
        <node concept="3uibUv" id="3x5dqQ12ke8" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
      <node concept="3clFbS" id="3x5dqQ12ked" role="3clF47">
        <node concept="3clFbJ" id="3x5dqQ12kee" role="3cqZAp">
          <node concept="2OqwBi" id="3x5dqQ12s5W" role="3clFbw">
            <node concept="Xl_RD" id="3x5dqQ12keD" role="2Oq$k0">
              <property role="Xl_RC" value="bootClasspath" />
            </node>
            <node concept="liA8E" id="3x5dqQ12s5X" role="2OqNvi">
              <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
              <node concept="37vLTw" id="3x5dqQ12s5Y" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12ke4" resolve="name" />
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ12keX" role="3clFbx">
            <node concept="3cpWs6" id="3x5dqQ12keV" role="3cqZAp">
              <node concept="359W_D" id="3x5dqQ1422E" role="3cqZAk">
                <ref role="359W_E" to="s7om:3nFPImNgRk8" resolve="MpsStartupScript" />
                <ref role="359W_F" to="s7om:3nFPImNgRsC" resolve="bootClasspath" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="3x5dqQ12keY" role="3cqZAp">
          <node concept="2OqwBi" id="3x5dqQ12s6d" role="3clFbw">
            <node concept="Xl_RD" id="3x5dqQ12kf0" role="2Oq$k0">
              <property role="Xl_RC" value="extBootClasspath" />
            </node>
            <node concept="liA8E" id="3x5dqQ12s6e" role="2OqNvi">
              <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
              <node concept="37vLTw" id="3x5dqQ12s6f" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12ke4" resolve="name" />
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ12kf4" role="3clFbx">
            <node concept="3cpWs6" id="3x5dqQ12kf2" role="3cqZAp">
              <node concept="359W_D" id="3x5dqQ1457Y" role="3cqZAk">
                <ref role="359W_E" to="s7om:3nFPImNgRk8" resolve="MpsStartupScript" />
                <ref role="359W_F" to="s7om:7mPGpETqNW1" resolve="extBootClasspath" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="3x5dqQ12kf5" role="3cqZAp">
          <node concept="2OqwBi" id="3x5dqQ12s6u" role="3clFbw">
            <node concept="Xl_RD" id="3x5dqQ12kf7" role="2Oq$k0">
              <property role="Xl_RC" value="vmOptions64" />
            </node>
            <node concept="liA8E" id="3x5dqQ12s6v" role="2OqNvi">
              <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
              <node concept="37vLTw" id="3x5dqQ12s6w" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12ke4" resolve="name" />
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ12kfb" role="3clFbx">
            <node concept="3cpWs6" id="3x5dqQ12kf9" role="3cqZAp">
              <node concept="359W_D" id="3x5dqQ147SL" role="3cqZAk">
                <ref role="359W_E" to="s7om:3nFPImNgRk8" resolve="MpsStartupScript" />
                <ref role="359W_F" to="s7om:2lwFGYOQzXr" resolve="vmOptions64" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="3x5dqQ12kfc" role="3cqZAp">
          <node concept="2OqwBi" id="3x5dqQ12s6J" role="3clFbw">
            <node concept="Xl_RD" id="3x5dqQ12kfe" role="2Oq$k0">
              <property role="Xl_RC" value="additionalJvmOptions" />
            </node>
            <node concept="liA8E" id="3x5dqQ12s6K" role="2OqNvi">
              <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
              <node concept="37vLTw" id="3x5dqQ12s6L" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12ke4" resolve="name" />
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ12kfj" role="3clFbx">
            <node concept="3cpWs6" id="3x5dqQ12kfh" role="3cqZAp">
              <node concept="359W_D" id="3x5dqQ14bvc" role="3cqZAk">
                <ref role="359W_E" to="s7om:3nFPImNgRk8" resolve="MpsStartupScript" />
                <ref role="359W_F" to="s7om:7mPGpETBx32" resolve="additionalJvmOptions" />
              </node>
            </node>
          </node>
        </node>
        <node concept="YS8fn" id="3x5dqQ12kfu" role="3cqZAp">
          <node concept="2ShNRf" id="3x5dqQ12s6M" role="YScLw">
            <node concept="1pGfFk" id="3x5dqQ12s71" role="2ShVmc">
              <ref role="37wK5l" to="wyt6:~IllegalArgumentException.&lt;init&gt;(java.lang.String)" resolve="IllegalArgumentException" />
              <node concept="37vLTw" id="3x5dqQ12s72" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12ke4" resolve="name" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12kfv" role="1B3o_S" />
      <node concept="3uibUv" id="3x5dqQ12kfw" role="3clF45">
        <ref role="3uigEE" to="c17a:~SContainmentLink" resolve="SContainmentLink" />
      </node>
    </node>
    <node concept="2YIFZL" id="3x5dqQ12kfx" role="jymVt">
      <property role="TrG5h" value="item" />
      <node concept="37vLTG" id="3x5dqQ12kfy" role="3clF46">
        <property role="TrG5h" value="script" />
        <node concept="3uibUv" id="3x5dqQ12kfz" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="37vLTG" id="3x5dqQ12kf$" role="3clF46">
        <property role="TrG5h" value="name" />
        <node concept="3uibUv" id="3x5dqQ12kf_" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
      <node concept="37vLTG" id="3x5dqQ12kfA" role="3clF46">
        <property role="TrG5h" value="value" />
        <node concept="3uibUv" id="3x5dqQ12kfB" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
      <node concept="3clFbS" id="3x5dqQ12kfC" role="3clF47">
        <node concept="3cpWs8" id="3x5dqQ12kfF" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kfD" role="3cpWs9">
            <property role="TrG5h" value="item" />
            <node concept="3uibUv" id="3x5dqQ12kfH" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="3x5dqQ12kfI" role="3cqZAp">
          <node concept="3fqX7Q" id="3x5dqQ15wRG" role="3clFbw">
            <node concept="1eOMI4" id="3x5dqQ15wRO" role="3fr31v">
              <node concept="22lmx$" id="3x5dqQ15wRH" role="1eOMHV">
                <node concept="2OqwBi" id="3x5dqQ15wSj" role="3uHU7B">
                  <node concept="Xl_RD" id="3x5dqQ15wRJ" role="2Oq$k0">
                    <property role="Xl_RC" value="bootClasspath" />
                  </node>
                  <node concept="liA8E" id="3x5dqQ15wSk" role="2OqNvi">
                    <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                    <node concept="37vLTw" id="3x5dqQ15wSl" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12kf$" resolve="name" />
                    </node>
                  </node>
                </node>
                <node concept="2OqwBi" id="3x5dqQ15wS$" role="3uHU7w">
                  <node concept="Xl_RD" id="3x5dqQ15wRM" role="2Oq$k0">
                    <property role="Xl_RC" value="extBootClasspath" />
                  </node>
                  <node concept="liA8E" id="3x5dqQ15wS_" role="2OqNvi">
                    <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                    <node concept="37vLTw" id="3x5dqQ15wSA" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12kf$" resolve="name" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="9aQIb" id="3x5dqQ12kg3" role="9aQIa">
            <node concept="3clFbS" id="3x5dqQ12kg4" role="9aQI4">
              <node concept="3clFbF" id="3x5dqQ12kg5" role="3cqZAp">
                <node concept="37vLTI" id="3x5dqQ12kg6" role="3clFbG">
                  <node concept="37vLTw" id="3x5dqQ12kg7" role="37vLTJ">
                    <ref role="3cqZAo" node="3x5dqQ12kfD" resolve="item" />
                  </node>
                  <node concept="2ShNRf" id="3x5dqQ13Yis" role="37vLTx">
                    <node concept="3zrR0B" id="3x5dqQ13Yit" role="2ShVmc">
                      <node concept="3Tqbb2" id="3x5dqQ13Yiu" role="3zrR0E">
                        <ref role="ehGHo" to="s7om:3nFPImNgRk9" resolve="ClassPathItem" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3clFbF" id="3x5dqQ12kga" role="3cqZAp">
                <node concept="2OqwBi" id="3x5dqQ12sza" role="3clFbG">
                  <node concept="37vLTw" id="3x5dqQ12s7W" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ12kfD" resolve="item" />
                  </node>
                  <node concept="liA8E" id="3x5dqQ12szb" role="2OqNvi">
                    <ref role="37wK5l" to="mhbf:~SNode.setProperty(org.jetbrains.mps.openapi.language.SProperty,java.lang.String)" resolve="setProperty" />
                    <node concept="355D3s" id="3x5dqQ14eg0" role="37wK5m">
                      <ref role="355D3t" to="s7om:3nFPImNgRk9" resolve="ClassPathItem" />
                      <ref role="355D3u" to="s7om:3nFPImNgRka" resolve="path" />
                    </node>
                    <node concept="37vLTw" id="3x5dqQ12szd" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12kfA" resolve="value" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ12kfT" role="3clFbx">
            <node concept="3clFbF" id="3x5dqQ12kfU" role="3cqZAp">
              <node concept="37vLTI" id="3x5dqQ12kfV" role="3clFbG">
                <node concept="37vLTw" id="3x5dqQ12kfW" role="37vLTJ">
                  <ref role="3cqZAo" node="3x5dqQ12kfD" resolve="item" />
                </node>
                <node concept="2ShNRf" id="3x5dqQ13YiB" role="37vLTx">
                  <node concept="3zrR0B" id="3x5dqQ13YiC" role="2ShVmc">
                    <node concept="3Tqbb2" id="3x5dqQ13YiD" role="3zrR0E">
                      <ref role="ehGHo" to="s7om:3nFPImNgRtc" resolve="SimpleVmOptions" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12kfZ" role="3cqZAp">
              <node concept="2OqwBi" id="3x5dqQ12szn" role="3clFbG">
                <node concept="37vLTw" id="3x5dqQ12s8n" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ12kfD" resolve="item" />
                </node>
                <node concept="liA8E" id="3x5dqQ12szo" role="2OqNvi">
                  <ref role="37wK5l" to="mhbf:~SNode.setProperty(org.jetbrains.mps.openapi.language.SProperty,java.lang.String)" resolve="setProperty" />
                  <node concept="355D3s" id="3x5dqQ14h0O" role="37wK5m">
                    <ref role="355D3t" to="s7om:3nFPImNgRtc" resolve="SimpleVmOptions" />
                    <ref role="355D3u" to="s7om:3nFPImNgRtd" resolve="options" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ12szq" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12kfA" resolve="value" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kge" role="3cqZAp">
          <node concept="2OqwBi" id="3x5dqQ12sz$" role="3clFbG">
            <node concept="37vLTw" id="3x5dqQ12s8t" role="2Oq$k0">
              <ref role="3cqZAo" node="3x5dqQ12kfy" resolve="script" />
            </node>
            <node concept="liA8E" id="3x5dqQ12sz_" role="2OqNvi">
              <ref role="37wK5l" to="mhbf:~SNode.addChild(org.jetbrains.mps.openapi.language.SContainmentLink,org.jetbrains.mps.openapi.model.SNode)" resolve="addChild" />
              <node concept="1rXfSq" id="3x5dqQ12szA" role="37wK5m">
                <ref role="37wK5l" node="3x5dqQ12ke3" resolve="role" />
                <node concept="37vLTw" id="3x5dqQ12szB" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kf$" resolve="name" />
                </node>
              </node>
              <node concept="37vLTw" id="3x5dqQ12szC" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12kfD" resolve="item" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="3x5dqQ12kgj" role="3cqZAp">
          <node concept="37vLTw" id="3x5dqQ12kgl" role="3cqZAk">
            <ref role="3cqZAo" node="3x5dqQ12kfD" resolve="item" />
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12kgm" role="1B3o_S" />
      <node concept="3uibUv" id="3x5dqQ12kgn" role="3clF45">
        <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
      </node>
    </node>
    <node concept="2YIFZL" id="3x5dqQ12kgo" role="jymVt">
      <property role="TrG5h" value="children" />
      <node concept="37vLTG" id="3x5dqQ12kgp" role="3clF46">
        <property role="TrG5h" value="script" />
        <node concept="3uibUv" id="3x5dqQ12kgq" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="37vLTG" id="3x5dqQ12kgr" role="3clF46">
        <property role="TrG5h" value="name" />
        <node concept="3uibUv" id="3x5dqQ12kgs" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
      <node concept="3clFbS" id="3x5dqQ12kgt" role="3clF47">
        <node concept="3cpWs8" id="3x5dqQ12kgv" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kgu" role="3cpWs9">
            <property role="TrG5h" value="result" />
            <node concept="3uibUv" id="3x5dqQ12kgw" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~List" resolve="List" />
              <node concept="3uibUv" id="3x5dqQ12kgx" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
            </node>
            <node concept="2ShNRf" id="3x5dqQ12s8A" role="33vP2m">
              <node concept="1pGfFk" id="3x5dqQ12s8F" role="2ShVmc">
                <property role="373rjd" value="true" />
                <ref role="37wK5l" to="33ny:~ArrayList.&lt;init&gt;()" resolve="ArrayList" />
                <node concept="3uibUv" id="3x5dqQ12s8G" role="1pMfVU">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="1DcWWT" id="3x5dqQ12kg$" role="3cqZAp">
          <node concept="2OqwBi" id="3x5dqQ12szM" role="1DdaDG">
            <node concept="37vLTw" id="3x5dqQ12s8J" role="2Oq$k0">
              <ref role="3cqZAo" node="3x5dqQ12kgp" resolve="script" />
            </node>
            <node concept="liA8E" id="3x5dqQ12szN" role="2OqNvi">
              <ref role="37wK5l" to="mhbf:~SNode.getChildren(org.jetbrains.mps.openapi.language.SContainmentLink)" resolve="getChildren" />
              <node concept="1rXfSq" id="3x5dqQ12szO" role="37wK5m">
                <ref role="37wK5l" node="3x5dqQ12ke3" resolve="role" />
                <node concept="37vLTw" id="3x5dqQ12szP" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kgr" resolve="name" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3cpWsn" id="3x5dqQ12kgL" role="1Duv9x">
            <property role="TrG5h" value="child" />
            <node concept="3uibUv" id="3x5dqQ12kgN" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ12kgK" role="2LFqv$">
            <node concept="3clFbF" id="3x5dqQ12kgF" role="3cqZAp">
              <node concept="2OqwBi" id="3x5dqQ12sA8" role="3clFbG">
                <node concept="37vLTw" id="3x5dqQ12s8T" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ12kgu" resolve="result" />
                </node>
                <node concept="liA8E" id="3x5dqQ12sA9" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
                  <node concept="37vLTw" id="3x5dqQ12sAa" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12kgL" resolve="child" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="3x5dqQ12kgT" role="3cqZAp">
          <node concept="37vLTw" id="3x5dqQ12kgU" role="3cqZAk">
            <ref role="3cqZAo" node="3x5dqQ12kgu" resolve="result" />
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12kgV" role="1B3o_S" />
      <node concept="3uibUv" id="3x5dqQ12kgW" role="3clF45">
        <ref role="3uigEE" to="33ny:~List" resolve="List" />
        <node concept="3uibUv" id="3x5dqQ12kgX" role="11_B2D">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
    </node>
    <node concept="2YIFZL" id="3x5dqQ12kgY" role="jymVt">
      <property role="TrG5h" value="value" />
      <node concept="37vLTG" id="3x5dqQ12kgZ" role="3clF46">
        <property role="TrG5h" value="item" />
        <node concept="3uibUv" id="3x5dqQ12kh0" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="3clFbS" id="3x5dqQ12kh1" role="3clF47">
        <node concept="3cpWs6" id="3x5dqQ12kh2" role="3cqZAp">
          <node concept="2OqwBi" id="3x5dqQ12sAk" role="3cqZAk">
            <node concept="37vLTw" id="3x5dqQ12s8Y" role="2Oq$k0">
              <ref role="3cqZAo" node="3x5dqQ12kgZ" resolve="item" />
            </node>
            <node concept="liA8E" id="3x5dqQ12sAl" role="2OqNvi">
              <ref role="37wK5l" to="mhbf:~SNode.getProperty(org.jetbrains.mps.openapi.language.SProperty)" resolve="getProperty" />
              <node concept="355D3s" id="3x5dqQ14kBf" role="37wK5m">
                <ref role="355D3t" to="s7om:3nFPImNgRtc" resolve="SimpleVmOptions" />
                <ref role="355D3u" to="s7om:3nFPImNgRtd" resolve="options" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12kh9" role="1B3o_S" />
      <node concept="3uibUv" id="3x5dqQ12kha" role="3clF45">
        <ref role="3uigEE" to="wyt6:~String" resolve="String" />
      </node>
    </node>
    <node concept="2YIFZL" id="3x5dqQ12khc" role="jymVt">
      <property role="TrG5h" value="comment" />
      <node concept="37vLTG" id="3x5dqQ12khd" role="3clF46">
        <property role="TrG5h" value="item" />
        <node concept="3uibUv" id="3x5dqQ12khe" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="37vLTG" id="3x5dqQ12khf" role="3clF46">
        <property role="TrG5h" value="commented" />
        <node concept="10P_77" id="3x5dqQ12khg" role="1tU5fm" />
      </node>
      <node concept="3clFbS" id="3x5dqQ12khh" role="3clF47">
        <node concept="3clFbF" id="3x5dqQ12khi" role="3cqZAp">
          <node concept="2OqwBi" id="3x5dqQ12sAw" role="3clFbG">
            <node concept="37vLTw" id="3x5dqQ12s93" role="2Oq$k0">
              <ref role="3cqZAo" node="3x5dqQ12khd" resolve="item" />
            </node>
            <node concept="liA8E" id="3x5dqQ12sAx" role="2OqNvi">
              <ref role="37wK5l" to="mhbf:~SNode.setProperty(org.jetbrains.mps.openapi.language.SProperty,java.lang.String)" resolve="setProperty" />
              <node concept="355D3s" id="3x5dqQ14no5" role="37wK5m">
                <ref role="355D3t" to="s7om:3nFPImNgRtc" resolve="SimpleVmOptions" />
                <ref role="355D3u" to="s7om:54lRqzvvvMy" resolve="commented" />
              </node>
              <node concept="2YIFZM" id="3x5dqQ12tzP" role="37wK5m">
                <ref role="1Pybhc" to="wyt6:~String" resolve="String" />
                <ref role="37wK5l" to="wyt6:~String.valueOf(boolean)" resolve="valueOf" />
                <node concept="37vLTw" id="3x5dqQ12tzQ" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12khf" resolve="commented" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12khn" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12kho" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12khp" role="jymVt">
      <property role="TrG5h" value="commented" />
      <node concept="37vLTG" id="3x5dqQ12khq" role="3clF46">
        <property role="TrG5h" value="item" />
        <node concept="3uibUv" id="3x5dqQ12khr" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="3clFbS" id="3x5dqQ12khs" role="3clF47">
        <node concept="3cpWs6" id="3x5dqQ12kht" role="3cqZAp">
          <node concept="2YIFZM" id="3x5dqQ12s9a" role="3cqZAk">
            <ref role="1Pybhc" to="wyt6:~Boolean" resolve="Boolean" />
            <ref role="37wK5l" to="wyt6:~Boolean.parseBoolean(java.lang.String)" resolve="parseBoolean" />
            <node concept="2OqwBi" id="3x5dqQ12t$0" role="37wK5m">
              <node concept="37vLTw" id="3x5dqQ12sAB" role="2Oq$k0">
                <ref role="3cqZAo" node="3x5dqQ12khq" resolve="item" />
              </node>
              <node concept="liA8E" id="3x5dqQ12t$1" role="2OqNvi">
                <ref role="37wK5l" to="mhbf:~SNode.getProperty(org.jetbrains.mps.openapi.language.SProperty)" resolve="getProperty" />
                <node concept="355D3s" id="3x5dqQ14q8O" role="37wK5m">
                  <ref role="355D3t" to="s7om:3nFPImNgRtc" resolve="SimpleVmOptions" />
                  <ref role="355D3u" to="s7om:54lRqzvvvMy" resolve="commented" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12khx" role="1B3o_S" />
      <node concept="10P_77" id="3x5dqQ12khy" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12khz" role="jymVt">
      <property role="TrG5h" value="require" />
      <node concept="37vLTG" id="3x5dqQ12kh$" role="3clF46">
        <property role="TrG5h" value="value" />
        <node concept="10P_77" id="3x5dqQ12kh_" role="1tU5fm" />
      </node>
      <node concept="37vLTG" id="3x5dqQ12khA" role="3clF46">
        <property role="TrG5h" value="message" />
        <node concept="3uibUv" id="3x5dqQ12khB" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
      <node concept="3clFbS" id="3x5dqQ12khC" role="3clF47">
        <node concept="3clFbJ" id="3x5dqQ12khD" role="3cqZAp">
          <node concept="3fqX7Q" id="3x5dqQ12khE" role="3clFbw">
            <node concept="37vLTw" id="3x5dqQ12khF" role="3fr31v">
              <ref role="3cqZAo" node="3x5dqQ12kh$" resolve="value" />
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ12khJ" role="3clFbx">
            <node concept="YS8fn" id="3x5dqQ12khI" role="3cqZAp">
              <node concept="2ShNRf" id="3x5dqQ12s9d" role="YScLw">
                <node concept="1pGfFk" id="3x5dqQ12sc6" role="2ShVmc">
                  <ref role="37wK5l" to="wyt6:~AssertionError.&lt;init&gt;(java.lang.Object)" resolve="AssertionError" />
                  <node concept="37vLTw" id="3x5dqQ12sc7" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12khA" resolve="message" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12khK" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12khL" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12khN" role="jymVt">
      <property role="TrG5h" value="same" />
      <node concept="37vLTG" id="3x5dqQ12khO" role="3clF46">
        <property role="TrG5h" value="expected" />
        <node concept="3uibUv" id="3x5dqQ12khP" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~Object" resolve="Object" />
        </node>
      </node>
      <node concept="37vLTG" id="3x5dqQ12khQ" role="3clF46">
        <property role="TrG5h" value="actual" />
        <node concept="3uibUv" id="3x5dqQ12khR" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~Object" resolve="Object" />
        </node>
      </node>
      <node concept="3clFbS" id="3x5dqQ12khS" role="3clF47">
        <node concept="3clFbF" id="3x5dqQ12khT" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12khU" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
            <node concept="3clFbC" id="3x5dqQ12khV" role="37wK5m">
              <node concept="37vLTw" id="3x5dqQ12khW" role="3uHU7B">
                <ref role="3cqZAo" node="3x5dqQ12khO" resolve="expected" />
              </node>
              <node concept="37vLTw" id="3x5dqQ12khX" role="3uHU7w">
                <ref role="3cqZAo" node="3x5dqQ12khQ" resolve="actual" />
              </node>
            </node>
            <node concept="Xl_RD" id="3x5dqQ12khY" role="37wK5m">
              <property role="Xl_RC" value="Existing node was replaced or paired with the wrong default" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12khZ" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12ki0" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12ki1" role="jymVt">
      <property role="TrG5h" value="reset" />
      <node concept="37vLTG" id="3x5dqQ12ki2" role="3clF46">
        <property role="TrG5h" value="script" />
        <node concept="3uibUv" id="3x5dqQ12ki3" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="37vLTG" id="3x5dqQ12ki4" role="3clF46">
        <property role="TrG5h" value="defaults" />
        <node concept="3uibUv" id="3x5dqQ12ki5" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
      <node concept="3clFbS" id="3x5dqQ12ki6" role="3clF47">
        <node concept="3clFbF" id="3x5dqQ12ki7" role="3cqZAp">
          <node concept="2YIFZM" id="3x5dqQ12sca" role="3clFbG">
            <ref role="1Pybhc" to="ovkb:3E3V7xVhWwO" resolve="DefaultStartupScript" />
            <ref role="37wK5l" to="ovkb:3x5dqQ12Rse" resolve="reset" />
            <node concept="37vLTw" id="3x5dqQ12scb" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12ki2" resolve="script" />
            </node>
            <node concept="37vLTw" id="3x5dqQ12scc" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12ki4" resolve="defaults" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="3x5dqQ12kib" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12kic" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12kid" role="jymVt">
      <property role="TrG5h" value="preservesUnchangedNodesInAllLists" />
      <node concept="3clFbS" id="3x5dqQ12kie" role="3clF47">
        <node concept="3cpWs8" id="3x5dqQ12kig" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kif" role="3cpWs9">
            <property role="TrG5h" value="names" />
            <node concept="10Q1$e" id="3x5dqQ12kii" role="1tU5fm">
              <node concept="3uibUv" id="3x5dqQ12kih" role="10Q1$1">
                <ref role="3uigEE" to="wyt6:~String" resolve="String" />
              </node>
            </node>
            <node concept="2BsdOp" id="3x5dqQ12kin" role="33vP2m">
              <node concept="Xl_RD" id="3x5dqQ12kij" role="2BsfMF">
                <property role="Xl_RC" value="bootClasspath" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kik" role="2BsfMF">
                <property role="Xl_RC" value="extBootClasspath" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kil" role="2BsfMF">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kim" role="2BsfMF">
                <property role="Xl_RC" value="additionalJvmOptions" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kip" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kio" role="3cpWs9">
            <property role="TrG5h" value="script" />
            <node concept="3uibUv" id="3x5dqQ12kiq" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ12kir" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kit" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kis" role="3cpWs9">
            <property role="TrG5h" value="defaults" />
            <node concept="3uibUv" id="3x5dqQ12kiu" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ12kiv" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kix" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kiw" role="3cpWs9">
            <property role="TrG5h" value="originals" />
            <node concept="3uibUv" id="3x5dqQ12kiy" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~List" resolve="List" />
              <node concept="3uibUv" id="3x5dqQ12kiz" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
            </node>
            <node concept="2ShNRf" id="3x5dqQ12scd" role="33vP2m">
              <node concept="1pGfFk" id="3x5dqQ12sci" role="2ShVmc">
                <property role="373rjd" value="true" />
                <ref role="37wK5l" to="33ny:~ArrayList.&lt;init&gt;()" resolve="ArrayList" />
                <node concept="3uibUv" id="3x5dqQ12scj" role="1pMfVU">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="1DcWWT" id="3x5dqQ12kiA" role="3cqZAp">
          <node concept="37vLTw" id="3x5dqQ12kiR" role="1DdaDG">
            <ref role="3cqZAo" node="3x5dqQ12kif" resolve="names" />
          </node>
          <node concept="3cpWsn" id="3x5dqQ12kiO" role="1Duv9x">
            <property role="TrG5h" value="name" />
            <node concept="3uibUv" id="3x5dqQ12kiQ" role="1tU5fm">
              <ref role="3uigEE" to="wyt6:~String" resolve="String" />
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ12kiC" role="2LFqv$">
            <node concept="3clFbF" id="3x5dqQ12kiD" role="3cqZAp">
              <node concept="2OqwBi" id="3x5dqQ12sCW" role="3clFbG">
                <node concept="37vLTw" id="3x5dqQ12scm" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ12kiw" resolve="originals" />
                </node>
                <node concept="liA8E" id="3x5dqQ12sCX" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
                  <node concept="1rXfSq" id="3x5dqQ12sCY" role="37wK5m">
                    <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                    <node concept="37vLTw" id="3x5dqQ12sCZ" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12kio" resolve="script" />
                    </node>
                    <node concept="37vLTw" id="3x5dqQ12sD0" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12kiO" resolve="name" />
                    </node>
                    <node concept="Xl_RD" id="3x5dqQ12sD1" role="37wK5m">
                      <property role="Xl_RC" value="stable" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12kiJ" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12kiK" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                <node concept="37vLTw" id="3x5dqQ12kiL" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kis" resolve="defaults" />
                </node>
                <node concept="37vLTw" id="3x5dqQ12kiM" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kiO" resolve="name" />
                </node>
                <node concept="Xl_RD" id="3x5dqQ12kiN" role="37wK5m">
                  <property role="Xl_RC" value="stable" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kiS" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kiT" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12ki1" resolve="reset" />
            <node concept="37vLTw" id="3x5dqQ12kiU" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12kio" resolve="script" />
            </node>
            <node concept="37vLTw" id="3x5dqQ12kiV" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12kis" resolve="defaults" />
            </node>
          </node>
        </node>
        <node concept="1Dw8fO" id="3x5dqQ12kiW" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kiX" role="1Duv9x">
            <property role="TrG5h" value="i" />
            <node concept="10Oyi0" id="3x5dqQ12kiZ" role="1tU5fm" />
            <node concept="3cmrfG" id="3x5dqQ12kj0" role="33vP2m">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
          <node concept="3eOVzh" id="3x5dqQ12kjh" role="1Dwp0S">
            <node concept="37vLTw" id="3x5dqQ12kji" role="3uHU7B">
              <ref role="3cqZAo" node="3x5dqQ12kiX" resolve="i" />
            </node>
            <node concept="2OqwBi" id="3x5dqQ12scz" role="3uHU7w">
              <node concept="37vLTw" id="3x5dqQ12scy" role="2Oq$k0">
                <ref role="3cqZAo" node="3x5dqQ12kif" resolve="names" />
              </node>
              <node concept="1Rwk04" id="3x5dqQ12uol" role="2OqNvi" />
            </node>
          </node>
          <node concept="3uNrnE" id="3x5dqQ12kjl" role="1Dwrff">
            <node concept="37vLTw" id="3x5dqQ12kjn" role="2$L3a6">
              <ref role="3cqZAo" node="3x5dqQ12kiX" resolve="i" />
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ12kjp" role="2LFqv$">
            <node concept="3clFbF" id="3x5dqQ12kjq" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12kjr" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                <node concept="3clFbC" id="3x5dqQ12kjs" role="37wK5m">
                  <node concept="2OqwBi" id="3x5dqQ12sgq" role="3uHU7B">
                    <node concept="1rXfSq" id="3x5dqQ12kju" role="2Oq$k0">
                      <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                      <node concept="37vLTw" id="3x5dqQ12kjv" role="37wK5m">
                        <ref role="3cqZAo" node="3x5dqQ12kio" resolve="script" />
                      </node>
                      <node concept="AH0OO" id="3x5dqQ12kjw" role="37wK5m">
                        <node concept="37vLTw" id="3x5dqQ12kjz" role="AHHXb">
                          <ref role="3cqZAo" node="3x5dqQ12kif" resolve="names" />
                        </node>
                        <node concept="37vLTw" id="3x5dqQ12kj$" role="AHEQo">
                          <ref role="3cqZAo" node="3x5dqQ12kiX" resolve="i" />
                        </node>
                      </node>
                    </node>
                    <node concept="liA8E" id="3x5dqQ12sgr" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                    </node>
                  </node>
                  <node concept="3cmrfG" id="3x5dqQ12kj_" role="3uHU7w">
                    <property role="3cmrfH" value="1" />
                  </node>
                </node>
                <node concept="Xl_RD" id="3x5dqQ12kjC" role="37wK5m">
                  <property role="Xl_RC" value="List size changed" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12kjF" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12kjH" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
                <node concept="2OqwBi" id="3x5dqQ12sFk" role="37wK5m">
                  <node concept="37vLTw" id="3x5dqQ12sgu" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ12kiw" resolve="originals" />
                  </node>
                  <node concept="liA8E" id="3x5dqQ12sFl" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                    <node concept="37vLTw" id="3x5dqQ12sFm" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12kiX" resolve="i" />
                    </node>
                  </node>
                </node>
                <node concept="2OqwBi" id="3x5dqQ12skm" role="37wK5m">
                  <node concept="1rXfSq" id="3x5dqQ12kjM" role="2Oq$k0">
                    <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                    <node concept="37vLTw" id="3x5dqQ12kjN" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12kio" resolve="script" />
                    </node>
                    <node concept="AH0OO" id="3x5dqQ12kjO" role="37wK5m">
                      <node concept="37vLTw" id="3x5dqQ12kjP" role="AHHXb">
                        <ref role="3cqZAo" node="3x5dqQ12kif" resolve="names" />
                      </node>
                      <node concept="37vLTw" id="3x5dqQ12kjQ" role="AHEQo">
                        <ref role="3cqZAo" node="3x5dqQ12kiX" resolve="i" />
                      </node>
                    </node>
                  </node>
                  <node concept="liA8E" id="3x5dqQ12skn" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                    <node concept="3cmrfG" id="3x5dqQ12sko" role="37wK5m">
                      <property role="3cmrfH" value="0" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="3x5dqQ12kjU" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12kjV" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12kjW" role="jymVt">
      <property role="TrG5h" value="synchronizesAddedRemovedAndReorderedClasspath" />
      <node concept="3clFbS" id="3x5dqQ12kjX" role="3clF47">
        <node concept="3cpWs8" id="3x5dqQ12kjZ" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kjY" role="3cpWs9">
            <property role="TrG5h" value="names" />
            <node concept="10Q1$e" id="3x5dqQ12kk3" role="1tU5fm">
              <node concept="3uibUv" id="3x5dqQ12kk0" role="10Q1$1">
                <ref role="3uigEE" to="wyt6:~String" resolve="String" />
              </node>
            </node>
            <node concept="2BsdOp" id="3x5dqQ12kk9" role="33vP2m">
              <node concept="Xl_RD" id="3x5dqQ12kk6" role="2BsfMF">
                <property role="Xl_RC" value="bootClasspath" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kk8" role="2BsfMF">
                <property role="Xl_RC" value="extBootClasspath" />
              </node>
            </node>
          </node>
        </node>
        <node concept="1DcWWT" id="3x5dqQ12kka" role="3cqZAp">
          <node concept="37vLTw" id="3x5dqQ12km3" role="1DdaDG">
            <ref role="3cqZAo" node="3x5dqQ12kjY" resolve="names" />
          </node>
          <node concept="3cpWsn" id="3x5dqQ12km0" role="1Duv9x">
            <property role="TrG5h" value="name" />
            <node concept="3uibUv" id="3x5dqQ12km2" role="1tU5fm">
              <ref role="3uigEE" to="wyt6:~String" resolve="String" />
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ12kkc" role="2LFqv$">
            <node concept="3cpWs8" id="3x5dqQ12kke" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kkd" role="3cpWs9">
                <property role="TrG5h" value="script" />
                <node concept="3uibUv" id="3x5dqQ12kkf" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ12kkg" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ12kki" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kkh" role="3cpWs9">
                <property role="TrG5h" value="defaults" />
                <node concept="3uibUv" id="3x5dqQ12kkj" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ12kkk" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ12kkm" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kkl" role="3cpWs9">
                <property role="TrG5h" value="a" />
                <node concept="3uibUv" id="3x5dqQ12kkn" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ12kko" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                  <node concept="37vLTw" id="3x5dqQ12kkp" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12kkd" resolve="script" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ12kkq" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12km0" resolve="name" />
                  </node>
                  <node concept="Xl_RD" id="3x5dqQ12kkr" role="37wK5m">
                    <property role="Xl_RC" value="a.jar" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12kks" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12kkt" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                <node concept="37vLTw" id="3x5dqQ12kku" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kkd" resolve="script" />
                </node>
                <node concept="37vLTw" id="3x5dqQ12kkv" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12km0" resolve="name" />
                </node>
                <node concept="Xl_RD" id="3x5dqQ12kkw" role="37wK5m">
                  <property role="Xl_RC" value="obsolete.jar" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ12kky" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kkx" role="3cpWs9">
                <property role="TrG5h" value="b" />
                <node concept="3uibUv" id="3x5dqQ12kkz" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ12kk$" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                  <node concept="37vLTw" id="3x5dqQ12kk_" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12kkd" resolve="script" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ12kkA" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12km0" resolve="name" />
                  </node>
                  <node concept="Xl_RD" id="3x5dqQ12kkB" role="37wK5m">
                    <property role="Xl_RC" value="b.jar" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ12kkD" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kkC" role="3cpWs9">
                <property role="TrG5h" value="defaultB" />
                <node concept="3uibUv" id="3x5dqQ12kkE" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ12kkF" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                  <node concept="37vLTw" id="3x5dqQ12kkG" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12kkh" resolve="defaults" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ12kkH" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12km0" resolve="name" />
                  </node>
                  <node concept="Xl_RD" id="3x5dqQ12kkI" role="37wK5m">
                    <property role="Xl_RC" value="b.jar" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ12kkK" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kkJ" role="3cpWs9">
                <property role="TrG5h" value="defaultC" />
                <node concept="3uibUv" id="3x5dqQ12kkL" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ12kkM" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                  <node concept="37vLTw" id="3x5dqQ12kkN" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12kkh" resolve="defaults" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ12kkO" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12km0" resolve="name" />
                  </node>
                  <node concept="Xl_RD" id="3x5dqQ12kkP" role="37wK5m">
                    <property role="Xl_RC" value="c.jar" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ12kkR" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kkQ" role="3cpWs9">
                <property role="TrG5h" value="defaultA" />
                <node concept="3uibUv" id="3x5dqQ12kkS" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ12kkT" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                  <node concept="37vLTw" id="3x5dqQ12kkU" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12kkh" resolve="defaults" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ12kkV" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12km0" resolve="name" />
                  </node>
                  <node concept="Xl_RD" id="3x5dqQ12kkW" role="37wK5m">
                    <property role="Xl_RC" value="a.jar" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12kkX" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12kkY" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12ki1" resolve="reset" />
                <node concept="37vLTw" id="3x5dqQ12kkZ" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kkd" resolve="script" />
                </node>
                <node concept="37vLTw" id="3x5dqQ12kl0" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kkh" resolve="defaults" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ12kl2" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kl1" role="3cpWs9">
                <property role="TrG5h" value="actual" />
                <node concept="3uibUv" id="3x5dqQ12kl3" role="1tU5fm">
                  <ref role="3uigEE" to="33ny:~List" resolve="List" />
                  <node concept="3uibUv" id="3x5dqQ12kl4" role="11_B2D">
                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                  </node>
                </node>
                <node concept="1rXfSq" id="3x5dqQ12kl5" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                  <node concept="37vLTw" id="3x5dqQ12kl6" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12kkd" resolve="script" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ12kl7" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12km0" resolve="name" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12kl8" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12kl9" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                <node concept="3clFbC" id="3x5dqQ12kla" role="37wK5m">
                  <node concept="2OqwBi" id="3x5dqQ12sHD" role="3uHU7B">
                    <node concept="37vLTw" id="3x5dqQ12skr" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ12kl1" resolve="actual" />
                    </node>
                    <node concept="liA8E" id="3x5dqQ12sHE" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                    </node>
                  </node>
                  <node concept="3cmrfG" id="3x5dqQ12klc" role="3uHU7w">
                    <property role="3cmrfH" value="3" />
                  </node>
                </node>
                <node concept="Xl_RD" id="3x5dqQ12kld" role="37wK5m">
                  <property role="Xl_RC" value="Classpath size differs from defaults" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12kle" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12klf" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
                <node concept="37vLTw" id="3x5dqQ12klg" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kkx" resolve="b" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ12sJX" role="37wK5m">
                  <node concept="37vLTw" id="3x5dqQ12skv" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ12kl1" resolve="actual" />
                  </node>
                  <node concept="liA8E" id="3x5dqQ12sJY" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                    <node concept="3cmrfG" id="3x5dqQ12sJZ" role="37wK5m">
                      <property role="3cmrfH" value="0" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12klj" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12klk" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
                <node concept="37vLTw" id="3x5dqQ12kll" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kkl" resolve="a" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ12sMi" role="37wK5m">
                  <node concept="37vLTw" id="3x5dqQ12sk$" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ12kl1" resolve="actual" />
                  </node>
                  <node concept="liA8E" id="3x5dqQ12sMj" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                    <node concept="3cmrfG" id="3x5dqQ12sMk" role="37wK5m">
                      <property role="3cmrfH" value="2" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12klo" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12klp" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                <node concept="2OqwBi" id="3x5dqQ12skP" role="37wK5m">
                  <node concept="Xl_RD" id="3x5dqQ12klr" role="2Oq$k0">
                    <property role="Xl_RC" value="c.jar" />
                  </node>
                  <node concept="liA8E" id="3x5dqQ12skQ" role="2OqNvi">
                    <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                    <node concept="2OqwBi" id="3x5dqQ12tNB" role="37wK5m">
                      <node concept="2OqwBi" id="3x5dqQ12tAt" role="2Oq$k0">
                        <node concept="37vLTw" id="3x5dqQ12sMv" role="2Oq$k0">
                          <ref role="3cqZAo" node="3x5dqQ12kl1" resolve="actual" />
                        </node>
                        <node concept="liA8E" id="3x5dqQ12tAu" role="2OqNvi">
                          <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                          <node concept="3cmrfG" id="3x5dqQ12tAv" role="37wK5m">
                            <property role="3cmrfH" value="1" />
                          </node>
                        </node>
                      </node>
                      <node concept="liA8E" id="3x5dqQ12tNC" role="2OqNvi">
                        <ref role="37wK5l" to="mhbf:~SNode.getProperty(org.jetbrains.mps.openapi.language.SProperty)" resolve="getProperty" />
                        <node concept="355D3s" id="3x5dqQ14tJj" role="37wK5m">
                          <ref role="355D3t" to="s7om:3nFPImNgRk9" resolve="ClassPathItem" />
                          <ref role="355D3u" to="s7om:3nFPImNgRka" resolve="path" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="Xl_RD" id="3x5dqQ12klw" role="37wK5m">
                  <property role="Xl_RC" value="New classpath entry is missing" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12klx" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12kly" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                <node concept="3y3z36" id="3x5dqQ12klz" role="37wK5m">
                  <node concept="2OqwBi" id="3x5dqQ12sOO" role="3uHU7B">
                    <node concept="37vLTw" id="3x5dqQ12skX" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ12kl1" resolve="actual" />
                    </node>
                    <node concept="liA8E" id="3x5dqQ12sOP" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                      <node concept="3cmrfG" id="3x5dqQ12sOQ" role="37wK5m">
                        <property role="3cmrfH" value="1" />
                      </node>
                    </node>
                  </node>
                  <node concept="37vLTw" id="3x5dqQ12klA" role="3uHU7w">
                    <ref role="3cqZAo" node="3x5dqQ12kkJ" resolve="defaultC" />
                  </node>
                </node>
                <node concept="Xl_RD" id="3x5dqQ12klB" role="37wK5m">
                  <property role="Xl_RC" value="Default node was moved into target" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12klC" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12klD" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
                <node concept="37vLTw" id="3x5dqQ12klE" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kkC" resolve="defaultB" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ12soc" role="37wK5m">
                  <node concept="1rXfSq" id="3x5dqQ12klG" role="2Oq$k0">
                    <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                    <node concept="37vLTw" id="3x5dqQ12klH" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12kkh" resolve="defaults" />
                    </node>
                    <node concept="37vLTw" id="3x5dqQ12klI" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12km0" resolve="name" />
                    </node>
                  </node>
                  <node concept="liA8E" id="3x5dqQ12sod" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                    <node concept="3cmrfG" id="3x5dqQ12soe" role="37wK5m">
                      <property role="3cmrfH" value="0" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12klK" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12klL" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
                <node concept="37vLTw" id="3x5dqQ12klM" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kkJ" resolve="defaultC" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ12srr" role="37wK5m">
                  <node concept="1rXfSq" id="3x5dqQ12klO" role="2Oq$k0">
                    <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                    <node concept="37vLTw" id="3x5dqQ12klP" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12kkh" resolve="defaults" />
                    </node>
                    <node concept="37vLTw" id="3x5dqQ12klQ" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12km0" resolve="name" />
                    </node>
                  </node>
                  <node concept="liA8E" id="3x5dqQ12srs" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                    <node concept="3cmrfG" id="3x5dqQ12srt" role="37wK5m">
                      <property role="3cmrfH" value="1" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12klS" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12klT" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
                <node concept="37vLTw" id="3x5dqQ12klU" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kkQ" resolve="defaultA" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ12suE" role="37wK5m">
                  <node concept="1rXfSq" id="3x5dqQ12klW" role="2Oq$k0">
                    <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                    <node concept="37vLTw" id="3x5dqQ12klX" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12kkh" resolve="defaults" />
                    </node>
                    <node concept="37vLTw" id="3x5dqQ12klY" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12km0" resolve="name" />
                    </node>
                  </node>
                  <node concept="liA8E" id="3x5dqQ12suF" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                    <node concept="3cmrfG" id="3x5dqQ12suG" role="37wK5m">
                      <property role="3cmrfH" value="2" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="3x5dqQ12km4" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12km5" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12km6" role="jymVt">
      <property role="TrG5h" value="preservesNodesWhenVmValuesChange" />
      <node concept="3clFbS" id="3x5dqQ12km7" role="3clF47">
        <node concept="3cpWs8" id="3x5dqQ12km9" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12km8" role="3cpWs9">
            <property role="TrG5h" value="names" />
            <node concept="10Q1$e" id="3x5dqQ12kmb" role="1tU5fm">
              <node concept="3uibUv" id="3x5dqQ12kma" role="10Q1$1">
                <ref role="3uigEE" to="wyt6:~String" resolve="String" />
              </node>
            </node>
            <node concept="2BsdOp" id="3x5dqQ12kme" role="33vP2m">
              <node concept="Xl_RD" id="3x5dqQ12kmc" role="2BsfMF">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kmd" role="2BsfMF">
                <property role="Xl_RC" value="additionalJvmOptions" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kmg" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kmf" role="3cpWs9">
            <property role="TrG5h" value="before" />
            <node concept="10Q1$e" id="3x5dqQ12kmi" role="1tU5fm">
              <node concept="3uibUv" id="3x5dqQ12kmh" role="10Q1$1">
                <ref role="3uigEE" to="wyt6:~String" resolve="String" />
              </node>
            </node>
            <node concept="2BsdOp" id="3x5dqQ12kmn" role="33vP2m">
              <node concept="Xl_RD" id="3x5dqQ12kmj" role="2BsfMF">
                <property role="Xl_RC" value="-Dfeature=old" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kmk" role="2BsfMF">
                <property role="Xl_RC" value="-Xmx1g" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kml" role="2BsfMF">
                <property role="Xl_RC" value="-XX:MaxRAMPercentage=50" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kmm" role="2BsfMF">
                <property role="Xl_RC" value="-XX:+UseG1GC" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ17BhT" role="2BsfMF">
                <property role="Xl_RC" value="--enable-native-access=old.module" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ17EPp" role="2BsfMF">
                <property role="Xl_RC" value="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ17IrQ" role="2BsfMF">
                <property role="Xl_RC" value="-Xmn256m" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kmp" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kmo" role="3cpWs9">
            <property role="TrG5h" value="after" />
            <node concept="10Q1$e" id="3x5dqQ12kmr" role="1tU5fm">
              <node concept="3uibUv" id="3x5dqQ12kmq" role="10Q1$1">
                <ref role="3uigEE" to="wyt6:~String" resolve="String" />
              </node>
            </node>
            <node concept="2BsdOp" id="3x5dqQ12kmw" role="33vP2m">
              <node concept="Xl_RD" id="3x5dqQ12kms" role="2BsfMF">
                <property role="Xl_RC" value="-Dfeature=new" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kmt" role="2BsfMF">
                <property role="Xl_RC" value="-Xmx2g" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kmu" role="2BsfMF">
                <property role="Xl_RC" value="-XX:MaxRAMPercentage=75" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kmv" role="2BsfMF">
                <property role="Xl_RC" value="-XX:-UseG1GC" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ17LcC" role="2BsfMF">
                <property role="Xl_RC" value="--enable-native-access=ALL-UNNAMED" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ17NXq" role="2BsfMF">
                <property role="Xl_RC" value="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5006" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ17QIk" role="2BsfMF">
                <property role="Xl_RC" value="-Xmn512m" />
              </node>
            </node>
          </node>
        </node>
        <node concept="1DcWWT" id="3x5dqQ12kmx" role="3cqZAp">
          <node concept="37vLTw" id="3x5dqQ12knZ" role="1DdaDG">
            <ref role="3cqZAo" node="3x5dqQ12km8" resolve="names" />
          </node>
          <node concept="3cpWsn" id="3x5dqQ12knW" role="1Duv9x">
            <property role="TrG5h" value="name" />
            <node concept="3uibUv" id="3x5dqQ12knY" role="1tU5fm">
              <ref role="3uigEE" to="wyt6:~String" resolve="String" />
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ12kmz" role="2LFqv$">
            <node concept="3cpWs8" id="3x5dqQ12km_" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12km$" role="3cpWs9">
                <property role="TrG5h" value="script" />
                <node concept="3uibUv" id="3x5dqQ12kmA" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ12kmB" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ12kmD" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kmC" role="3cpWs9">
                <property role="TrG5h" value="defaults" />
                <node concept="3uibUv" id="3x5dqQ12kmE" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ12kmF" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ12kmH" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kmG" role="3cpWs9">
                <property role="TrG5h" value="originals" />
                <node concept="3uibUv" id="3x5dqQ12kmI" role="1tU5fm">
                  <ref role="3uigEE" to="33ny:~List" resolve="List" />
                  <node concept="3uibUv" id="3x5dqQ12kmJ" role="11_B2D">
                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                  </node>
                </node>
                <node concept="2ShNRf" id="3x5dqQ12suH" role="33vP2m">
                  <node concept="1pGfFk" id="3x5dqQ12suM" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" to="33ny:~ArrayList.&lt;init&gt;()" resolve="ArrayList" />
                    <node concept="3uibUv" id="3x5dqQ12suN" role="1pMfVU">
                      <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="1Dw8fO" id="3x5dqQ12kmM" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kmN" role="1Duv9x">
                <property role="TrG5h" value="i" />
                <node concept="10Oyi0" id="3x5dqQ12kmP" role="1tU5fm" />
                <node concept="3cmrfG" id="3x5dqQ12kmQ" role="33vP2m">
                  <property role="3cmrfH" value="0" />
                </node>
              </node>
              <node concept="3eOVzh" id="3x5dqQ12kmR" role="1Dwp0S">
                <node concept="37vLTw" id="3x5dqQ12kmS" role="3uHU7B">
                  <ref role="3cqZAo" node="3x5dqQ12kmN" resolve="i" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ12suR" role="3uHU7w">
                  <node concept="37vLTw" id="3x5dqQ12suQ" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ12kmf" resolve="before" />
                  </node>
                  <node concept="1Rwk04" id="3x5dqQ12uom" role="2OqNvi" />
                </node>
              </node>
              <node concept="3uNrnE" id="3x5dqQ12kmV" role="1Dwrff">
                <node concept="37vLTw" id="3x5dqQ12kmW" role="2$L3a6">
                  <ref role="3cqZAo" node="3x5dqQ12kmN" resolve="i" />
                </node>
              </node>
              <node concept="3clFbS" id="3x5dqQ12kmY" role="2LFqv$">
                <node concept="3clFbF" id="3x5dqQ12kmZ" role="3cqZAp">
                  <node concept="2OqwBi" id="3x5dqQ12sR9" role="3clFbG">
                    <node concept="37vLTw" id="3x5dqQ12suV" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ12kmG" resolve="originals" />
                    </node>
                    <node concept="liA8E" id="3x5dqQ12sRa" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
                      <node concept="1rXfSq" id="3x5dqQ12sRb" role="37wK5m">
                        <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                        <node concept="37vLTw" id="3x5dqQ12sRc" role="37wK5m">
                          <ref role="3cqZAo" node="3x5dqQ12km$" resolve="script" />
                        </node>
                        <node concept="37vLTw" id="3x5dqQ12sRd" role="37wK5m">
                          <ref role="3cqZAo" node="3x5dqQ12knW" resolve="name" />
                        </node>
                        <node concept="AH0OO" id="3x5dqQ12sRe" role="37wK5m">
                          <node concept="37vLTw" id="3x5dqQ12sRf" role="AHHXb">
                            <ref role="3cqZAo" node="3x5dqQ12kmf" resolve="before" />
                          </node>
                          <node concept="37vLTw" id="3x5dqQ12sRg" role="AHEQo">
                            <ref role="3cqZAo" node="3x5dqQ12kmN" resolve="i" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="3clFbF" id="3x5dqQ12kn7" role="3cqZAp">
                  <node concept="1rXfSq" id="3x5dqQ12kn8" role="3clFbG">
                    <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                    <node concept="37vLTw" id="3x5dqQ12kn9" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12kmC" resolve="defaults" />
                    </node>
                    <node concept="37vLTw" id="3x5dqQ12kna" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ12knW" resolve="name" />
                    </node>
                    <node concept="AH0OO" id="3x5dqQ12knb" role="37wK5m">
                      <node concept="37vLTw" id="3x5dqQ12knc" role="AHHXb">
                        <ref role="3cqZAo" node="3x5dqQ12kmo" resolve="after" />
                      </node>
                      <node concept="37vLTw" id="3x5dqQ12knd" role="AHEQo">
                        <ref role="3cqZAo" node="3x5dqQ12kmN" resolve="i" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12kne" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12knf" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12ki1" resolve="reset" />
                <node concept="37vLTw" id="3x5dqQ12kng" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12km$" resolve="script" />
                </node>
                <node concept="37vLTw" id="3x5dqQ12knh" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ12kmC" resolve="defaults" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ12knj" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12kni" role="3cpWs9">
                <property role="TrG5h" value="actual" />
                <node concept="3uibUv" id="3x5dqQ12knk" role="1tU5fm">
                  <ref role="3uigEE" to="33ny:~List" resolve="List" />
                  <node concept="3uibUv" id="3x5dqQ12knl" role="11_B2D">
                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                  </node>
                </node>
                <node concept="1rXfSq" id="3x5dqQ12knm" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                  <node concept="37vLTw" id="3x5dqQ12knn" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12km$" resolve="script" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ12kno" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ12knW" resolve="name" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ12knp" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ12knq" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                <node concept="3clFbC" id="3x5dqQ12knr" role="37wK5m">
                  <node concept="2OqwBi" id="3x5dqQ12sTz" role="3uHU7B">
                    <node concept="37vLTw" id="3x5dqQ12sv9" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ12kni" resolve="actual" />
                    </node>
                    <node concept="liA8E" id="3x5dqQ12sT$" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                    </node>
                  </node>
                  <node concept="2OqwBi" id="3x5dqQ12sve" role="3uHU7w">
                    <node concept="37vLTw" id="3x5dqQ12svd" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ12kmo" resolve="after" />
                    </node>
                    <node concept="1Rwk04" id="3x5dqQ12uon" role="2OqNvi" />
                  </node>
                </node>
                <node concept="Xl_RD" id="3x5dqQ12knu" role="37wK5m">
                  <property role="Xl_RC" value="VM options size differs from defaults" />
                </node>
              </node>
            </node>
            <node concept="1Dw8fO" id="3x5dqQ12knv" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ12knw" role="1Duv9x">
                <property role="TrG5h" value="i" />
                <node concept="10Oyi0" id="3x5dqQ12kny" role="1tU5fm" />
                <node concept="3cmrfG" id="3x5dqQ12knz" role="33vP2m">
                  <property role="3cmrfH" value="0" />
                </node>
              </node>
              <node concept="3eOVzh" id="3x5dqQ12kn$" role="1Dwp0S">
                <node concept="37vLTw" id="3x5dqQ12kn_" role="3uHU7B">
                  <ref role="3cqZAo" node="3x5dqQ12knw" resolve="i" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ12svj" role="3uHU7w">
                  <node concept="37vLTw" id="3x5dqQ12svi" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ12kmo" resolve="after" />
                  </node>
                  <node concept="1Rwk04" id="3x5dqQ12uoo" role="2OqNvi" />
                </node>
              </node>
              <node concept="3uNrnE" id="3x5dqQ12knC" role="1Dwrff">
                <node concept="37vLTw" id="3x5dqQ12knD" role="2$L3a6">
                  <ref role="3cqZAo" node="3x5dqQ12knw" resolve="i" />
                </node>
              </node>
              <node concept="3clFbS" id="3x5dqQ12knF" role="2LFqv$">
                <node concept="3clFbF" id="3x5dqQ12knG" role="3cqZAp">
                  <node concept="1rXfSq" id="3x5dqQ12knH" role="3clFbG">
                    <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
                    <node concept="2OqwBi" id="3x5dqQ12sVR" role="37wK5m">
                      <node concept="37vLTw" id="3x5dqQ12svn" role="2Oq$k0">
                        <ref role="3cqZAo" node="3x5dqQ12kmG" resolve="originals" />
                      </node>
                      <node concept="liA8E" id="3x5dqQ12sVS" role="2OqNvi">
                        <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                        <node concept="37vLTw" id="3x5dqQ12sVT" role="37wK5m">
                          <ref role="3cqZAo" node="3x5dqQ12knw" resolve="i" />
                        </node>
                      </node>
                    </node>
                    <node concept="2OqwBi" id="3x5dqQ12sYc" role="37wK5m">
                      <node concept="37vLTw" id="3x5dqQ12svs" role="2Oq$k0">
                        <ref role="3cqZAo" node="3x5dqQ12kni" resolve="actual" />
                      </node>
                      <node concept="liA8E" id="3x5dqQ12sYd" role="2OqNvi">
                        <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                        <node concept="37vLTw" id="3x5dqQ12sYe" role="37wK5m">
                          <ref role="3cqZAo" node="3x5dqQ12knw" resolve="i" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="3clFbF" id="3x5dqQ12knM" role="3cqZAp">
                  <node concept="1rXfSq" id="3x5dqQ12knN" role="3clFbG">
                    <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                    <node concept="2OqwBi" id="3x5dqQ12swh" role="37wK5m">
                      <node concept="AH0OO" id="3x5dqQ12knP" role="2Oq$k0">
                        <node concept="37vLTw" id="3x5dqQ12knQ" role="AHHXb">
                          <ref role="3cqZAo" node="3x5dqQ12kmo" resolve="after" />
                        </node>
                        <node concept="37vLTw" id="3x5dqQ12knR" role="AHEQo">
                          <ref role="3cqZAo" node="3x5dqQ12knw" resolve="i" />
                        </node>
                      </node>
                      <node concept="liA8E" id="3x5dqQ12swi" role="2OqNvi">
                        <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                        <node concept="1rXfSq" id="3x5dqQ12swj" role="37wK5m">
                          <ref role="37wK5l" node="3x5dqQ12kgY" resolve="value" />
                          <node concept="2OqwBi" id="3x5dqQ12tCM" role="37wK5m">
                            <node concept="37vLTw" id="3x5dqQ12sYh" role="2Oq$k0">
                              <ref role="3cqZAo" node="3x5dqQ12kni" resolve="actual" />
                            </node>
                            <node concept="liA8E" id="3x5dqQ12tCN" role="2OqNvi">
                              <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                              <node concept="37vLTw" id="3x5dqQ12tCO" role="37wK5m">
                                <ref role="3cqZAo" node="3x5dqQ12knw" resolve="i" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="Xl_RD" id="3x5dqQ12knV" role="37wK5m">
                      <property role="Xl_RC" value="VM option value was not updated" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="3x5dqQ12ko0" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12ko1" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12ko2" role="jymVt">
      <property role="TrG5h" value="reservesExactMatchesBeforeMatchingChangedDuplicates" />
      <node concept="3clFbS" id="3x5dqQ12ko3" role="3clF47">
        <node concept="3cpWs8" id="3x5dqQ12ko5" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12ko4" role="3cpWs9">
            <property role="TrG5h" value="script" />
            <node concept="3uibUv" id="3x5dqQ12ko6" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ12ko7" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12ko9" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12ko8" role="3cpWs9">
            <property role="TrG5h" value="defaults" />
            <node concept="3uibUv" id="3x5dqQ12koa" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ12kob" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kod" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12koc" role="3cpWs9">
            <property role="TrG5h" value="exact" />
            <node concept="3uibUv" id="3x5dqQ12koe" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ12kof" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
              <node concept="37vLTw" id="3x5dqQ12kog" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12ko4" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12koh" role="37wK5m">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12koi" role="37wK5m">
                <property role="Xl_RC" value="-Dfeature=keep" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kok" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12koj" role="3cpWs9">
            <property role="TrG5h" value="changed" />
            <node concept="3uibUv" id="3x5dqQ12kol" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ12kom" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
              <node concept="37vLTw" id="3x5dqQ12kon" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12ko4" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12koo" role="37wK5m">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kop" role="37wK5m">
                <property role="Xl_RC" value="-Dfeature=old" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kor" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12koq" role="3cpWs9">
            <property role="TrG5h" value="duplicate" />
            <node concept="3uibUv" id="3x5dqQ12kos" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ12kot" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
              <node concept="37vLTw" id="3x5dqQ12kou" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12ko4" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kov" role="37wK5m">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kow" role="37wK5m">
                <property role="Xl_RC" value="-Dfeature=keep" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kox" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12koy" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
            <node concept="37vLTw" id="3x5dqQ12koz" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12ko8" resolve="defaults" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12ko$" role="37wK5m">
              <property role="Xl_RC" value="vmOptions64" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12ko_" role="37wK5m">
              <property role="Xl_RC" value="-Dfeature=new" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12koA" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12koB" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
            <node concept="37vLTw" id="3x5dqQ12koC" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12ko8" resolve="defaults" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12koD" role="37wK5m">
              <property role="Xl_RC" value="vmOptions64" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12koE" role="37wK5m">
              <property role="Xl_RC" value="-Dfeature=keep" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12koF" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12koG" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
            <node concept="37vLTw" id="3x5dqQ12koH" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12ko8" resolve="defaults" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12koI" role="37wK5m">
              <property role="Xl_RC" value="vmOptions64" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12koJ" role="37wK5m">
              <property role="Xl_RC" value="-Dfeature=keep" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12koK" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12koL" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12ki1" resolve="reset" />
            <node concept="37vLTw" id="3x5dqQ12koM" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12ko4" resolve="script" />
            </node>
            <node concept="37vLTw" id="3x5dqQ12koN" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12ko8" resolve="defaults" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12koP" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12koO" role="3cpWs9">
            <property role="TrG5h" value="actual" />
            <node concept="3uibUv" id="3x5dqQ12koQ" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~List" resolve="List" />
              <node concept="3uibUv" id="3x5dqQ12koR" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
            </node>
            <node concept="1rXfSq" id="3x5dqQ12koS" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
              <node concept="37vLTw" id="3x5dqQ12koT" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12ko4" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12koU" role="37wK5m">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12koV" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12koW" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
            <node concept="3clFbC" id="3x5dqQ12koX" role="37wK5m">
              <node concept="2OqwBi" id="3x5dqQ12t0A" role="3uHU7B">
                <node concept="37vLTw" id="3x5dqQ12sws" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ12koO" resolve="actual" />
                </node>
                <node concept="liA8E" id="3x5dqQ12t0B" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                </node>
              </node>
              <node concept="3cmrfG" id="3x5dqQ12koZ" role="3uHU7w">
                <property role="3cmrfH" value="3" />
              </node>
            </node>
            <node concept="Xl_RD" id="3x5dqQ12kp0" role="37wK5m">
              <property role="Xl_RC" value="Duplicate entries were lost" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kp1" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kp2" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
            <node concept="37vLTw" id="3x5dqQ12kp3" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12koj" resolve="changed" />
            </node>
            <node concept="2OqwBi" id="3x5dqQ12t2U" role="37wK5m">
              <node concept="37vLTw" id="3x5dqQ12sww" role="2Oq$k0">
                <ref role="3cqZAo" node="3x5dqQ12koO" resolve="actual" />
              </node>
              <node concept="liA8E" id="3x5dqQ12t2V" role="2OqNvi">
                <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                <node concept="3cmrfG" id="3x5dqQ12t2W" role="37wK5m">
                  <property role="3cmrfH" value="0" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kp7" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kp8" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
            <node concept="37vLTw" id="3x5dqQ12kp9" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12koc" resolve="exact" />
            </node>
            <node concept="2OqwBi" id="3x5dqQ12t5f" role="37wK5m">
              <node concept="37vLTw" id="3x5dqQ12sw_" role="2Oq$k0">
                <ref role="3cqZAo" node="3x5dqQ12koO" resolve="actual" />
              </node>
              <node concept="liA8E" id="3x5dqQ12t5g" role="2OqNvi">
                <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                <node concept="3cmrfG" id="3x5dqQ12t5h" role="37wK5m">
                  <property role="3cmrfH" value="1" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kpc" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kpd" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
            <node concept="37vLTw" id="3x5dqQ12kpe" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12koq" resolve="duplicate" />
            </node>
            <node concept="2OqwBi" id="3x5dqQ12t7$" role="37wK5m">
              <node concept="37vLTw" id="3x5dqQ12swE" role="2Oq$k0">
                <ref role="3cqZAo" node="3x5dqQ12koO" resolve="actual" />
              </node>
              <node concept="liA8E" id="3x5dqQ12t7_" role="2OqNvi">
                <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                <node concept="3cmrfG" id="3x5dqQ12t7A" role="37wK5m">
                  <property role="3cmrfH" value="2" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kph" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kpi" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
            <node concept="2OqwBi" id="3x5dqQ12swV" role="37wK5m">
              <node concept="Xl_RD" id="3x5dqQ12kpk" role="2Oq$k0">
                <property role="Xl_RC" value="-Dfeature=new" />
              </node>
              <node concept="liA8E" id="3x5dqQ12swW" role="2OqNvi">
                <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                <node concept="1rXfSq" id="3x5dqQ12swX" role="37wK5m">
                  <ref role="37wK5l" node="3x5dqQ12kgY" resolve="value" />
                  <node concept="2OqwBi" id="3x5dqQ12tF7" role="37wK5m">
                    <node concept="37vLTw" id="3x5dqQ12t7D" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ12koO" resolve="actual" />
                    </node>
                    <node concept="liA8E" id="3x5dqQ12tF8" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                      <node concept="3cmrfG" id="3x5dqQ12tF9" role="37wK5m">
                        <property role="3cmrfH" value="0" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="Xl_RD" id="3x5dqQ12kpo" role="37wK5m">
              <property role="Xl_RC" value="Changed duplicate was not updated" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="3x5dqQ12kpp" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12kpq" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12kpr" role="jymVt">
      <property role="TrG5h" value="matchesRepeatedOptionsByTheirArgumentKey" />
      <node concept="3clFbS" id="3x5dqQ12kps" role="3clF47">
        <node concept="3cpWs8" id="3x5dqQ12kpu" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kpt" role="3cpWs9">
            <property role="TrG5h" value="script" />
            <node concept="3uibUv" id="3x5dqQ12kpv" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ12kpw" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kpy" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kpx" role="3cpWs9">
            <property role="TrG5h" value="defaults" />
            <node concept="3uibUv" id="3x5dqQ12kpz" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ12kp$" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kpA" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kp_" role="3cpWs9">
            <property role="TrG5h" value="lang" />
            <node concept="3uibUv" id="3x5dqQ12kpB" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ12kpC" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
              <node concept="37vLTw" id="3x5dqQ12kpD" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12kpt" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kpE" role="37wK5m">
                <property role="Xl_RC" value="additionalJvmOptions" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kpF" role="37wK5m">
                <property role="Xl_RC" value="--add-opens=java.base/java.lang=old.module" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ15WGq" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ15WGp" role="3cpWs9">
            <property role="TrG5h" value="io" />
            <node concept="3uibUv" id="3x5dqQ15WGr" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ15WGs" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
              <node concept="37vLTw" id="3x5dqQ15WGt" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12kpt" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ15WGu" role="37wK5m">
                <property role="Xl_RC" value="additionalJvmOptions" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ15WGv" role="37wK5m">
                <property role="Xl_RC" value="--add-opens=java.base/java.io=ALL-UNNAMED" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kpN" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kpM" role="3cpWs9">
            <property role="TrG5h" value="util" />
            <node concept="3uibUv" id="3x5dqQ12kpO" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ12kpP" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
              <node concept="37vLTw" id="3x5dqQ12kpQ" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12kpt" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kpR" role="37wK5m">
                <property role="Xl_RC" value="additionalJvmOptions" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kpS" role="37wK5m">
                <property role="Xl_RC" value="--add-opens=java.base/java.util=ALL-UNNAMED" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kpT" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kpU" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
            <node concept="37vLTw" id="3x5dqQ12kpV" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12kpx" resolve="defaults" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12kpW" role="37wK5m">
              <property role="Xl_RC" value="additionalJvmOptions" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12kpX" role="37wK5m">
              <property role="Xl_RC" value="--add-opens=java.base/java.net=ALL-UNNAMED" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kpY" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kpZ" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
            <node concept="37vLTw" id="3x5dqQ12kq0" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12kpx" resolve="defaults" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12kq1" role="37wK5m">
              <property role="Xl_RC" value="additionalJvmOptions" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12kq2" role="37wK5m">
              <property role="Xl_RC" value="--add-opens=java.base/java.lang=ALL-UNNAMED" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kq4" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kq5" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
            <node concept="37vLTw" id="3x5dqQ12kq6" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12kpx" resolve="defaults" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12kq7" role="37wK5m">
              <property role="Xl_RC" value="additionalJvmOptions" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ12kq8" role="37wK5m">
              <property role="Xl_RC" value="--add-opens=java.base/java.util=ALL-UNNAMED" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kq9" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kqa" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12ki1" resolve="reset" />
            <node concept="37vLTw" id="3x5dqQ12kqb" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12kpt" resolve="script" />
            </node>
            <node concept="37vLTw" id="3x5dqQ12kqc" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12kpx" resolve="defaults" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ12kqe" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ12kqd" role="3cpWs9">
            <property role="TrG5h" value="actual" />
            <node concept="3uibUv" id="3x5dqQ12kqf" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~List" resolve="List" />
              <node concept="3uibUv" id="3x5dqQ12kqg" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
            </node>
            <node concept="1rXfSq" id="3x5dqQ12kqh" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
              <node concept="37vLTw" id="3x5dqQ12kqi" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ12kpt" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ12kqj" role="37wK5m">
                <property role="Xl_RC" value="additionalJvmOptions" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kqk" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kql" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
            <node concept="3clFbC" id="3x5dqQ12kqm" role="37wK5m">
              <node concept="2OqwBi" id="3x5dqQ12t9Y" role="3uHU7B">
                <node concept="37vLTw" id="3x5dqQ12sx6" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ12kqd" resolve="actual" />
                </node>
                <node concept="liA8E" id="3x5dqQ12t9Z" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                </node>
              </node>
              <node concept="3cmrfG" id="3x5dqQ12kqo" role="3uHU7w">
                <property role="3cmrfH" value="3" />
              </node>
            </node>
            <node concept="Xl_RD" id="3x5dqQ12kqp" role="37wK5m">
              <property role="Xl_RC" value="Repeated option entries were lost" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kqq" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kqr" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
            <node concept="37vLTw" id="3x5dqQ12kqs" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12kp_" resolve="lang" />
            </node>
            <node concept="2OqwBi" id="3x5dqQ12tci" role="37wK5m">
              <node concept="37vLTw" id="3x5dqQ12sxa" role="2Oq$k0">
                <ref role="3cqZAo" node="3x5dqQ12kqd" resolve="actual" />
              </node>
              <node concept="liA8E" id="3x5dqQ12tcj" role="2OqNvi">
                <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                <node concept="3cmrfG" id="3x5dqQ12tck" role="37wK5m">
                  <property role="3cmrfH" value="1" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kqw" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kqx" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
            <node concept="37vLTw" id="3x5dqQ12kqy" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ12kpM" resolve="util" />
            </node>
            <node concept="2OqwBi" id="3x5dqQ12teB" role="37wK5m">
              <node concept="37vLTw" id="3x5dqQ12sxf" role="2Oq$k0">
                <ref role="3cqZAo" node="3x5dqQ12kqd" resolve="actual" />
              </node>
              <node concept="liA8E" id="3x5dqQ12teC" role="2OqNvi">
                <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                <node concept="3cmrfG" id="3x5dqQ12teD" role="37wK5m">
                  <property role="3cmrfH" value="2" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ12kqA" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ12kqB" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
            <node concept="2OqwBi" id="3x5dqQ12sxw" role="37wK5m">
              <node concept="Xl_RD" id="3x5dqQ12kqE" role="2Oq$k0">
                <property role="Xl_RC" value="--add-opens=java.base/java.net=ALL-UNNAMED" />
              </node>
              <node concept="liA8E" id="3x5dqQ12sxx" role="2OqNvi">
                <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                <node concept="1rXfSq" id="3x5dqQ12sxy" role="37wK5m">
                  <ref role="37wK5l" node="3x5dqQ12kgY" resolve="value" />
                  <node concept="2OqwBi" id="3x5dqQ12tHs" role="37wK5m">
                    <node concept="37vLTw" id="3x5dqQ12teG" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ12kqd" resolve="actual" />
                    </node>
                    <node concept="liA8E" id="3x5dqQ12tHt" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                      <node concept="3cmrfG" id="3x5dqQ12tHu" role="37wK5m">
                        <property role="3cmrfH" value="0" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="Xl_RD" id="3x5dqQ12kqL" role="37wK5m">
              <property role="Xl_RC" value="New package option is missing" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ169vg" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ169vh" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
            <node concept="3y3z36" id="3x5dqQ169vi" role="37wK5m">
              <node concept="37vLTw" id="3x5dqQ169vj" role="3uHU7B">
                <ref role="3cqZAo" node="3x5dqQ15WGp" resolve="io" />
              </node>
              <node concept="2OqwBi" id="3x5dqQ169xQ" role="3uHU7w">
                <node concept="37vLTw" id="3x5dqQ169vx" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ12kqd" resolve="actual" />
                </node>
                <node concept="liA8E" id="3x5dqQ169xR" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                  <node concept="3cmrfG" id="3x5dqQ169xS" role="37wK5m">
                    <property role="3cmrfH" value="0" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="Xl_RD" id="3x5dqQ169vm" role="37wK5m">
              <property role="Xl_RC" value="Unrelated package option was reused" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="3x5dqQ12kqM" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12kqN" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ12kqO" role="jymVt">
      <property role="TrG5h" value="resetsCommentsAndIsIdempotent" />
      <node concept="3clFbS" id="3x5dqQ1a9yY" role="3clF47">
        <node concept="3cpWs8" id="3x5dqQ1a9vv" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ1a9vu" role="3cpWs9">
            <property role="TrG5h" value="names" />
            <node concept="10Q1$e" id="3x5dqQ1a9vx" role="1tU5fm">
              <node concept="3uibUv" id="3x5dqQ1a9vw" role="10Q1$1">
                <ref role="3uigEE" to="wyt6:~String" resolve="String" />
              </node>
            </node>
            <node concept="2BsdOp" id="3x5dqQ1a9v$" role="33vP2m">
              <node concept="Xl_RD" id="3x5dqQ1a9vy" role="2BsfMF">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ1a9vz" role="2BsfMF">
                <property role="Xl_RC" value="additionalJvmOptions" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ1a9vA" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ1a9v_" role="3cpWs9">
            <property role="TrG5h" value="options" />
            <node concept="10Q1$e" id="3x5dqQ1a9vC" role="1tU5fm">
              <node concept="3uibUv" id="3x5dqQ1a9vB" role="10Q1$1">
                <ref role="3uigEE" to="wyt6:~String" resolve="String" />
              </node>
            </node>
            <node concept="2BsdOp" id="3x5dqQ1a9vJ" role="33vP2m">
              <node concept="Xl_RD" id="3x5dqQ1a9vD" role="2BsfMF">
                <property role="Xl_RC" value="-Xmx2g" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ1a9vE" role="2BsfMF">
                <property role="Xl_RC" value="-Ddisabled=true" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ1a9vF" role="2BsfMF">
                <property role="Xl_RC" value="-ea" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ1a9vG" role="2BsfMF">
                <property role="Xl_RC" value="-javaagent:agent.jar=enabled" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ1a9vH" role="2BsfMF">
                <property role="Xl_RC" value="-Xmx1g -ea" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ1a9vI" role="2BsfMF">
                <property role="Xl_RC" value="" />
              </node>
            </node>
          </node>
        </node>
        <node concept="1DcWWT" id="3x5dqQ1a9vK" role="3cqZAp">
          <node concept="37vLTw" id="3x5dqQ1a9yX" role="1DdaDG">
            <ref role="3cqZAo" node="3x5dqQ1a9vu" resolve="names" />
          </node>
          <node concept="3cpWsn" id="3x5dqQ1a9yU" role="1Duv9x">
            <property role="TrG5h" value="name" />
            <node concept="3uibUv" id="3x5dqQ1a9yW" role="1tU5fm">
              <ref role="3uigEE" to="wyt6:~String" resolve="String" />
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ1a9vM" role="2LFqv$">
            <node concept="3cpWs8" id="3x5dqQ1a9vO" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ1a9vN" role="3cpWs9">
                <property role="TrG5h" value="script" />
                <node concept="3uibUv" id="3x5dqQ1a9vP" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ1a9vQ" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ1a9vS" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ1a9vR" role="3cpWs9">
                <property role="TrG5h" value="defaults" />
                <node concept="3uibUv" id="3x5dqQ1a9vT" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ1a9vU" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ1a9vW" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ1a9vV" role="3cpWs9">
                <property role="TrG5h" value="originals" />
                <node concept="3uibUv" id="3x5dqQ1a9vX" role="1tU5fm">
                  <ref role="3uigEE" to="33ny:~List" resolve="List" />
                  <node concept="3uibUv" id="3x5dqQ1a9vY" role="11_B2D">
                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                  </node>
                </node>
                <node concept="2ShNRf" id="3x5dqQ1a9Ei" role="33vP2m">
                  <node concept="1pGfFk" id="3x5dqQ1a9En" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" to="33ny:~ArrayList.&lt;init&gt;()" resolve="ArrayList" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="1Dw8fO" id="3x5dqQ1a9w0" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ1a9w1" role="1Duv9x">
                <property role="TrG5h" value="i" />
                <node concept="10Oyi0" id="3x5dqQ1a9w3" role="1tU5fm" />
                <node concept="3cmrfG" id="3x5dqQ1a9w4" role="33vP2m">
                  <property role="3cmrfH" value="0" />
                </node>
              </node>
              <node concept="3eOVzh" id="3x5dqQ1a9w5" role="1Dwp0S">
                <node concept="37vLTw" id="3x5dqQ1a9w6" role="3uHU7B">
                  <ref role="3cqZAo" node="3x5dqQ1a9w1" resolve="i" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ1a9Er" role="3uHU7w">
                  <node concept="37vLTw" id="3x5dqQ1a9Eq" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ1a9v_" resolve="options" />
                  </node>
                  <node concept="1Rwk04" id="3x5dqQ1aagF" role="2OqNvi" />
                </node>
              </node>
              <node concept="3uNrnE" id="3x5dqQ1a9w9" role="1Dwrff">
                <node concept="37vLTw" id="3x5dqQ1a9wa" role="2$L3a6">
                  <ref role="3cqZAo" node="3x5dqQ1a9w1" resolve="i" />
                </node>
              </node>
              <node concept="3clFbS" id="3x5dqQ1a9wc" role="2LFqv$">
                <node concept="3clFbF" id="3x5dqQ1a9wd" role="3cqZAp">
                  <node concept="2OqwBi" id="3x5dqQ1a9O9" role="3clFbG">
                    <node concept="37vLTw" id="3x5dqQ1a9Ev" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ1a9vV" resolve="originals" />
                    </node>
                    <node concept="liA8E" id="3x5dqQ1a9Oa" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
                      <node concept="1rXfSq" id="3x5dqQ1a9Ob" role="37wK5m">
                        <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                        <node concept="37vLTw" id="3x5dqQ1a9Oc" role="37wK5m">
                          <ref role="3cqZAo" node="3x5dqQ1a9vN" resolve="script" />
                        </node>
                        <node concept="37vLTw" id="3x5dqQ1a9Od" role="37wK5m">
                          <ref role="3cqZAo" node="3x5dqQ1a9yU" resolve="name" />
                        </node>
                        <node concept="AH0OO" id="3x5dqQ1a9Oe" role="37wK5m">
                          <node concept="37vLTw" id="3x5dqQ1a9Of" role="AHHXb">
                            <ref role="3cqZAo" node="3x5dqQ1a9v_" resolve="options" />
                          </node>
                          <node concept="37vLTw" id="3x5dqQ1a9Og" role="AHEQo">
                            <ref role="3cqZAo" node="3x5dqQ1a9w1" resolve="i" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="3clFbF" id="3x5dqQ1a9wl" role="3cqZAp">
                  <node concept="1rXfSq" id="3x5dqQ1a9wm" role="3clFbG">
                    <ref role="37wK5l" node="3x5dqQ12khc" resolve="comment" />
                    <node concept="2OqwBi" id="3x5dqQ1a9Qz" role="37wK5m">
                      <node concept="37vLTw" id="3x5dqQ1a9ED" role="2Oq$k0">
                        <ref role="3cqZAo" node="3x5dqQ1a9vV" resolve="originals" />
                      </node>
                      <node concept="liA8E" id="3x5dqQ1a9Q$" role="2OqNvi">
                        <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                        <node concept="37vLTw" id="3x5dqQ1a9Q_" role="37wK5m">
                          <ref role="3cqZAo" node="3x5dqQ1a9w1" resolve="i" />
                        </node>
                      </node>
                    </node>
                    <node concept="3clFbC" id="3x5dqQ1a9wp" role="37wK5m">
                      <node concept="2dk9JS" id="3x5dqQ1a9wq" role="3uHU7B">
                        <node concept="37vLTw" id="3x5dqQ1a9wr" role="3uHU7B">
                          <ref role="3cqZAo" node="3x5dqQ1a9w1" resolve="i" />
                        </node>
                        <node concept="3cmrfG" id="3x5dqQ1a9ws" role="3uHU7w">
                          <property role="3cmrfH" value="2" />
                        </node>
                      </node>
                      <node concept="3cmrfG" id="3x5dqQ1a9wt" role="3uHU7w">
                        <property role="3cmrfH" value="0" />
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="3clFbF" id="3x5dqQ1a9wu" role="3cqZAp">
                  <node concept="1rXfSq" id="3x5dqQ1a9wv" role="3clFbG">
                    <ref role="37wK5l" node="3x5dqQ12khc" resolve="comment" />
                    <node concept="1rXfSq" id="3x5dqQ1a9ww" role="37wK5m">
                      <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                      <node concept="37vLTw" id="3x5dqQ1a9wx" role="37wK5m">
                        <ref role="3cqZAo" node="3x5dqQ1a9vR" resolve="defaults" />
                      </node>
                      <node concept="37vLTw" id="3x5dqQ1a9wy" role="37wK5m">
                        <ref role="3cqZAo" node="3x5dqQ1a9yU" resolve="name" />
                      </node>
                      <node concept="AH0OO" id="3x5dqQ1a9wz" role="37wK5m">
                        <node concept="37vLTw" id="3x5dqQ1a9w$" role="AHHXb">
                          <ref role="3cqZAo" node="3x5dqQ1a9v_" resolve="options" />
                        </node>
                        <node concept="37vLTw" id="3x5dqQ1a9w_" role="AHEQo">
                          <ref role="3cqZAo" node="3x5dqQ1a9w1" resolve="i" />
                        </node>
                      </node>
                    </node>
                    <node concept="3y3z36" id="3x5dqQ1a9wA" role="37wK5m">
                      <node concept="2dk9JS" id="3x5dqQ1a9wB" role="3uHU7B">
                        <node concept="37vLTw" id="3x5dqQ1a9wC" role="3uHU7B">
                          <ref role="3cqZAo" node="3x5dqQ1a9w1" resolve="i" />
                        </node>
                        <node concept="3cmrfG" id="3x5dqQ1a9wD" role="3uHU7w">
                          <property role="3cmrfH" value="2" />
                        </node>
                      </node>
                      <node concept="3cmrfG" id="3x5dqQ1a9wE" role="3uHU7w">
                        <property role="3cmrfH" value="0" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9wF" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ1a9wG" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12ki1" resolve="reset" />
                <node concept="37vLTw" id="3x5dqQ1a9wH" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9vN" resolve="script" />
                </node>
                <node concept="37vLTw" id="3x5dqQ1a9wI" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9vR" resolve="defaults" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ1a9wK" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ1a9wJ" role="3cpWs9">
                <property role="TrG5h" value="first" />
                <node concept="3uibUv" id="3x5dqQ1a9wL" role="1tU5fm">
                  <ref role="3uigEE" to="33ny:~List" resolve="List" />
                  <node concept="3uibUv" id="3x5dqQ1a9wM" role="11_B2D">
                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                  </node>
                </node>
                <node concept="1rXfSq" id="3x5dqQ1a9wN" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                  <node concept="37vLTw" id="3x5dqQ1a9wO" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ1a9vN" resolve="script" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ1a9wP" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ1a9yU" resolve="name" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9wQ" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ1a9wR" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                <node concept="3clFbC" id="3x5dqQ1a9wS" role="37wK5m">
                  <node concept="2OqwBi" id="3x5dqQ1a9SS" role="3uHU7B">
                    <node concept="37vLTw" id="3x5dqQ1a9EI" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ1a9wJ" resolve="first" />
                    </node>
                    <node concept="liA8E" id="3x5dqQ1a9ST" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                    </node>
                  </node>
                  <node concept="2OqwBi" id="3x5dqQ1a9EN" role="3uHU7w">
                    <node concept="37vLTw" id="3x5dqQ1a9EM" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ1a9v_" resolve="options" />
                    </node>
                    <node concept="1Rwk04" id="3x5dqQ1aagG" role="2OqNvi" />
                  </node>
                </node>
                <node concept="Xl_RD" id="3x5dqQ1a9wV" role="37wK5m">
                  <property role="Xl_RC" value="Reset changed option count" />
                </node>
              </node>
            </node>
            <node concept="1Dw8fO" id="3x5dqQ1a9wW" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ1a9wX" role="1Duv9x">
                <property role="TrG5h" value="i" />
                <node concept="10Oyi0" id="3x5dqQ1a9wZ" role="1tU5fm" />
                <node concept="3cmrfG" id="3x5dqQ1a9x0" role="33vP2m">
                  <property role="3cmrfH" value="0" />
                </node>
              </node>
              <node concept="3eOVzh" id="3x5dqQ1a9x1" role="1Dwp0S">
                <node concept="37vLTw" id="3x5dqQ1a9x2" role="3uHU7B">
                  <ref role="3cqZAo" node="3x5dqQ1a9wX" resolve="i" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ1a9ES" role="3uHU7w">
                  <node concept="37vLTw" id="3x5dqQ1a9ER" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ1a9v_" resolve="options" />
                  </node>
                  <node concept="1Rwk04" id="3x5dqQ1aagH" role="2OqNvi" />
                </node>
              </node>
              <node concept="3uNrnE" id="3x5dqQ1a9x5" role="1Dwrff">
                <node concept="37vLTw" id="3x5dqQ1a9x6" role="2$L3a6">
                  <ref role="3cqZAo" node="3x5dqQ1a9wX" resolve="i" />
                </node>
              </node>
              <node concept="3clFbS" id="3x5dqQ1a9x8" role="2LFqv$">
                <node concept="3clFbF" id="3x5dqQ1a9x9" role="3cqZAp">
                  <node concept="1rXfSq" id="3x5dqQ1a9xa" role="3clFbG">
                    <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                    <node concept="3clFbC" id="3x5dqQ1a9xb" role="37wK5m">
                      <node concept="2OqwBi" id="3x5dqQ1a9Vc" role="3uHU7B">
                        <node concept="37vLTw" id="3x5dqQ1a9EW" role="2Oq$k0">
                          <ref role="3cqZAo" node="3x5dqQ1a9wJ" resolve="first" />
                        </node>
                        <node concept="liA8E" id="3x5dqQ1a9Vd" role="2OqNvi">
                          <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                          <node concept="37vLTw" id="3x5dqQ1a9Ve" role="37wK5m">
                            <ref role="3cqZAo" node="3x5dqQ1a9wX" resolve="i" />
                          </node>
                        </node>
                      </node>
                      <node concept="2OqwBi" id="3x5dqQ1a9Xx" role="3uHU7w">
                        <node concept="37vLTw" id="3x5dqQ1a9F1" role="2Oq$k0">
                          <ref role="3cqZAo" node="3x5dqQ1a9vV" resolve="originals" />
                        </node>
                        <node concept="liA8E" id="3x5dqQ1a9Xy" role="2OqNvi">
                          <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                          <node concept="37vLTw" id="3x5dqQ1a9Xz" role="37wK5m">
                            <ref role="3cqZAo" node="3x5dqQ1a9wX" resolve="i" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="3cpWs3" id="3x5dqQ1a9xg" role="37wK5m">
                      <node concept="Xl_RD" id="3x5dqQ1a9xh" role="3uHU7B">
                        <property role="Xl_RC" value="Comment-only reset replaced " />
                      </node>
                      <node concept="AH0OO" id="3x5dqQ1a9xi" role="3uHU7w">
                        <node concept="37vLTw" id="3x5dqQ1a9xj" role="AHHXb">
                          <ref role="3cqZAo" node="3x5dqQ1a9v_" resolve="options" />
                        </node>
                        <node concept="37vLTw" id="3x5dqQ1a9xk" role="AHEQo">
                          <ref role="3cqZAo" node="3x5dqQ1a9wX" resolve="i" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="3clFbF" id="3x5dqQ1a9xl" role="3cqZAp">
                  <node concept="1rXfSq" id="3x5dqQ1a9xm" role="3clFbG">
                    <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                    <node concept="3clFbC" id="3x5dqQ1a9xn" role="37wK5m">
                      <node concept="1rXfSq" id="3x5dqQ1a9xo" role="3uHU7B">
                        <ref role="37wK5l" node="3x5dqQ12khp" resolve="commented" />
                        <node concept="2OqwBi" id="3x5dqQ1a9ZQ" role="37wK5m">
                          <node concept="37vLTw" id="3x5dqQ1a9F6" role="2Oq$k0">
                            <ref role="3cqZAo" node="3x5dqQ1a9wJ" resolve="first" />
                          </node>
                          <node concept="liA8E" id="3x5dqQ1a9ZR" role="2OqNvi">
                            <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                            <node concept="37vLTw" id="3x5dqQ1a9ZS" role="37wK5m">
                              <ref role="3cqZAo" node="3x5dqQ1a9wX" resolve="i" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="1eOMI4" id="3x5dqQ1a9xw" role="3uHU7w">
                        <node concept="3y3z36" id="3x5dqQ1a9xr" role="1eOMHV">
                          <node concept="2dk9JS" id="3x5dqQ1a9xs" role="3uHU7B">
                            <node concept="37vLTw" id="3x5dqQ1a9xt" role="3uHU7B">
                              <ref role="3cqZAo" node="3x5dqQ1a9wX" resolve="i" />
                            </node>
                            <node concept="3cmrfG" id="3x5dqQ1a9xu" role="3uHU7w">
                              <property role="3cmrfH" value="2" />
                            </node>
                          </node>
                          <node concept="3cmrfG" id="3x5dqQ1a9xv" role="3uHU7w">
                            <property role="3cmrfH" value="0" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="Xl_RD" id="3x5dqQ1a9xx" role="37wK5m">
                      <property role="Xl_RC" value="Comment state differs from defaults" />
                    </node>
                  </node>
                </node>
                <node concept="3clFbF" id="3x5dqQ1a9xy" role="3cqZAp">
                  <node concept="1rXfSq" id="3x5dqQ1a9xz" role="3clFbG">
                    <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                    <node concept="2OqwBi" id="3x5dqQ1a9FZ" role="37wK5m">
                      <node concept="AH0OO" id="3x5dqQ1a9x_" role="2Oq$k0">
                        <node concept="37vLTw" id="3x5dqQ1a9xA" role="AHHXb">
                          <ref role="3cqZAo" node="3x5dqQ1a9v_" resolve="options" />
                        </node>
                        <node concept="37vLTw" id="3x5dqQ1a9xB" role="AHEQo">
                          <ref role="3cqZAo" node="3x5dqQ1a9wX" resolve="i" />
                        </node>
                      </node>
                      <node concept="liA8E" id="3x5dqQ1a9G0" role="2OqNvi">
                        <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                        <node concept="1rXfSq" id="3x5dqQ1a9G1" role="37wK5m">
                          <ref role="37wK5l" node="3x5dqQ12kgY" resolve="value" />
                          <node concept="2OqwBi" id="3x5dqQ1aa4_" role="37wK5m">
                            <node concept="37vLTw" id="3x5dqQ1a9ZV" role="2Oq$k0">
                              <ref role="3cqZAo" node="3x5dqQ1a9wJ" resolve="first" />
                            </node>
                            <node concept="liA8E" id="3x5dqQ1aa4A" role="2OqNvi">
                              <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                              <node concept="37vLTw" id="3x5dqQ1aa4B" role="37wK5m">
                                <ref role="3cqZAo" node="3x5dqQ1a9wX" resolve="i" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="Xl_RD" id="3x5dqQ1a9xF" role="37wK5m">
                      <property role="Xl_RC" value="Comment-only reset changed option text" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9xG" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ1a9xH" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12ki1" resolve="reset" />
                <node concept="37vLTw" id="3x5dqQ1a9xI" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9vN" resolve="script" />
                </node>
                <node concept="37vLTw" id="3x5dqQ1a9xJ" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9vR" resolve="defaults" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ1a9xL" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ1a9xK" role="3cpWs9">
                <property role="TrG5h" value="second" />
                <node concept="3uibUv" id="3x5dqQ1a9xM" role="1tU5fm">
                  <ref role="3uigEE" to="33ny:~List" resolve="List" />
                  <node concept="3uibUv" id="3x5dqQ1a9xN" role="11_B2D">
                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                  </node>
                </node>
                <node concept="1rXfSq" id="3x5dqQ1a9xO" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                  <node concept="37vLTw" id="3x5dqQ1a9xP" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ1a9vN" resolve="script" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ1a9xQ" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ1a9yU" resolve="name" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9xR" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ1a9xS" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                <node concept="2OqwBi" id="3x5dqQ1aa2g" role="37wK5m">
                  <node concept="37vLTw" id="3x5dqQ1a9G6" role="2Oq$k0">
                    <ref role="3cqZAo" node="3x5dqQ1a9xK" resolve="second" />
                  </node>
                  <node concept="liA8E" id="3x5dqQ1aa2h" role="2OqNvi">
                    <ref role="37wK5l" to="wyt6:~Object.equals(java.lang.Object)" resolve="equals" />
                    <node concept="37vLTw" id="3x5dqQ1aa2i" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ1a9wJ" resolve="first" />
                    </node>
                  </node>
                </node>
                <node concept="Xl_RD" id="3x5dqQ1a9xV" role="37wK5m">
                  <property role="Xl_RC" value="Repeated reset replaced options" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9xW" role="3cqZAp">
              <node concept="37vLTI" id="3x5dqQ1a9xX" role="3clFbG">
                <node concept="37vLTw" id="3x5dqQ1a9xY" role="37vLTJ">
                  <ref role="3cqZAo" node="3x5dqQ1a9vN" resolve="script" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ1a9xZ" role="37vLTx">
                  <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9y0" role="3cqZAp">
              <node concept="37vLTI" id="3x5dqQ1a9y1" role="3clFbG">
                <node concept="37vLTw" id="3x5dqQ1a9y2" role="37vLTJ">
                  <ref role="3cqZAo" node="3x5dqQ1a9vR" resolve="defaults" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ1a9y3" role="37vLTx">
                  <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ1a9y5" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ1a9y4" role="3cpWs9">
                <property role="TrG5h" value="disabled" />
                <node concept="3uibUv" id="3x5dqQ1a9y6" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ1a9y7" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                  <node concept="37vLTw" id="3x5dqQ1a9y8" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ1a9vN" resolve="script" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ1a9y9" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ1a9yU" resolve="name" />
                  </node>
                  <node concept="Xl_RD" id="3x5dqQ1a9ya" role="37wK5m">
                    <property role="Xl_RC" value="-ea" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9yb" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ1a9yc" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khc" resolve="comment" />
                <node concept="37vLTw" id="3x5dqQ1a9yd" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9y4" resolve="disabled" />
                </node>
                <node concept="3clFbT" id="3x5dqQ1a9ye" role="37wK5m">
                  <property role="3clFbU" value="true" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="3x5dqQ1a9yg" role="3cqZAp">
              <node concept="3cpWsn" id="3x5dqQ1a9yf" role="3cpWs9">
                <property role="TrG5h" value="active" />
                <node concept="3uibUv" id="3x5dqQ1a9yh" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="3x5dqQ1a9yi" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                  <node concept="37vLTw" id="3x5dqQ1a9yj" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ1a9vN" resolve="script" />
                  </node>
                  <node concept="37vLTw" id="3x5dqQ1a9yk" role="37wK5m">
                    <ref role="3cqZAo" node="3x5dqQ1a9yU" resolve="name" />
                  </node>
                  <node concept="Xl_RD" id="3x5dqQ1a9yl" role="37wK5m">
                    <property role="Xl_RC" value="-ea" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9ym" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ1a9yn" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                <node concept="37vLTw" id="3x5dqQ1a9yo" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9vR" resolve="defaults" />
                </node>
                <node concept="37vLTw" id="3x5dqQ1a9yp" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9yU" resolve="name" />
                </node>
                <node concept="Xl_RD" id="3x5dqQ1a9yq" role="37wK5m">
                  <property role="Xl_RC" value="-ea" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9yr" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ1a9ys" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                <node concept="37vLTw" id="3x5dqQ1a9yt" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9vR" resolve="defaults" />
                </node>
                <node concept="37vLTw" id="3x5dqQ1a9yu" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9yU" resolve="name" />
                </node>
                <node concept="Xl_RD" id="3x5dqQ1a9yv" role="37wK5m">
                  <property role="Xl_RC" value="-ea" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9yw" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ1a9yx" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12ki1" resolve="reset" />
                <node concept="37vLTw" id="3x5dqQ1a9yy" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9vN" resolve="script" />
                </node>
                <node concept="37vLTw" id="3x5dqQ1a9yz" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9vR" resolve="defaults" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9y$" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ1a9y_" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
                <node concept="37vLTw" id="3x5dqQ1a9yA" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9yf" resolve="active" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ1a9IX" role="37wK5m">
                  <node concept="1rXfSq" id="3x5dqQ1a9yC" role="2Oq$k0">
                    <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                    <node concept="37vLTw" id="3x5dqQ1a9yD" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ1a9vN" resolve="script" />
                    </node>
                    <node concept="37vLTw" id="3x5dqQ1a9yE" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ1a9yU" resolve="name" />
                    </node>
                  </node>
                  <node concept="liA8E" id="3x5dqQ1a9IY" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                    <node concept="3cmrfG" id="3x5dqQ1a9IZ" role="37wK5m">
                      <property role="3cmrfH" value="0" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9yG" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ1a9yH" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
                <node concept="37vLTw" id="3x5dqQ1a9yI" role="37wK5m">
                  <ref role="3cqZAo" node="3x5dqQ1a9y4" resolve="disabled" />
                </node>
                <node concept="2OqwBi" id="3x5dqQ1a9LO" role="37wK5m">
                  <node concept="1rXfSq" id="3x5dqQ1a9yK" role="2Oq$k0">
                    <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                    <node concept="37vLTw" id="3x5dqQ1a9yL" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ1a9vN" resolve="script" />
                    </node>
                    <node concept="37vLTw" id="3x5dqQ1a9yM" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ1a9yU" resolve="name" />
                    </node>
                  </node>
                  <node concept="liA8E" id="3x5dqQ1a9LP" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                    <node concept="3cmrfG" id="3x5dqQ1a9LQ" role="37wK5m">
                      <property role="3cmrfH" value="1" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3x5dqQ1a9yO" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ1a9yP" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                <node concept="3fqX7Q" id="3x5dqQ1a9yQ" role="37wK5m">
                  <node concept="1rXfSq" id="3x5dqQ1a9yR" role="3fr31v">
                    <ref role="37wK5l" node="3x5dqQ12khp" resolve="commented" />
                    <node concept="37vLTw" id="3x5dqQ1a9yS" role="37wK5m">
                      <ref role="3cqZAo" node="3x5dqQ1a9y4" resolve="disabled" />
                    </node>
                  </node>
                </node>
                <node concept="Xl_RD" id="3x5dqQ1a9yT" role="37wK5m">
                  <property role="Xl_RC" value="Comment state of duplicate was not reset" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="3x5dqQ12ksK" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ12ksL" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="3x5dqQ14RcR" role="jymVt">
      <property role="TrG5h" value="leavesAmbiguousAndUnknownOptionsUnpaired" />
      <node concept="3clFbS" id="3x5dqQ14RcS" role="3clF47">
        <node concept="3cpWs8" id="3x5dqQ14RcU" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ14RcT" role="3cpWs9">
            <property role="TrG5h" value="script" />
            <node concept="3uibUv" id="3x5dqQ14RcV" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ14RcW" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ14RcY" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ14RcX" role="3cpWs9">
            <property role="TrG5h" value="defaults" />
            <node concept="3uibUv" id="3x5dqQ14RcZ" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ14Rd0" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ14Rd2" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ14Rd1" role="3cpWs9">
            <property role="TrG5h" value="first" />
            <node concept="3uibUv" id="3x5dqQ14Rd3" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ14Rd4" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
              <node concept="37vLTw" id="3x5dqQ14Rd5" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ14RcT" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ14Rd6" role="37wK5m">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ14Rd7" role="37wK5m">
                <property role="Xl_RC" value="-Dfeature=old1" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ14Rd9" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ14Rd8" role="3cpWs9">
            <property role="TrG5h" value="second" />
            <node concept="3uibUv" id="3x5dqQ14Rda" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ14Rdb" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
              <node concept="37vLTw" id="3x5dqQ14Rdc" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ14RcT" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ14Rdd" role="37wK5m">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ14Rde" role="37wK5m">
                <property role="Xl_RC" value="-Dfeature=old2" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ14Rdg" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ14Rdf" role="3cpWs9">
            <property role="TrG5h" value="unknown" />
            <node concept="3uibUv" id="3x5dqQ14Rdh" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ14Rdi" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
              <node concept="37vLTw" id="3x5dqQ14Rdj" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ14RcT" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ14Rdk" role="37wK5m">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ14Rdl" role="37wK5m">
                <property role="Xl_RC" value="--custom=old" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ14Rdn" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ14Rdm" role="3cpWs9">
            <property role="TrG5h" value="compound" />
            <node concept="3uibUv" id="3x5dqQ14Rdo" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
            <node concept="1rXfSq" id="3x5dqQ14Rdp" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
              <node concept="37vLTw" id="3x5dqQ14Rdq" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ14RcT" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ14Rdr" role="37wK5m">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ14Rds" role="37wK5m">
                <property role="Xl_RC" value="-Xmx1g -Dfeature=old" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ14Rdt" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ14Rdu" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
            <node concept="37vLTw" id="3x5dqQ14Rdv" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ14RcX" resolve="defaults" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ14Rdw" role="37wK5m">
              <property role="Xl_RC" value="vmOptions64" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ14Rdx" role="37wK5m">
              <property role="Xl_RC" value="-Dfeature=new1" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ14Rdy" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ14Rdz" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
            <node concept="37vLTw" id="3x5dqQ14Rd$" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ14RcX" resolve="defaults" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ14Rd_" role="37wK5m">
              <property role="Xl_RC" value="vmOptions64" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ14RdA" role="37wK5m">
              <property role="Xl_RC" value="-Dfeature=new2" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ14RdB" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ14RdC" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
            <node concept="37vLTw" id="3x5dqQ14RdD" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ14RcX" resolve="defaults" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ14RdE" role="37wK5m">
              <property role="Xl_RC" value="vmOptions64" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ14RdF" role="37wK5m">
              <property role="Xl_RC" value="--custom=new" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ14RdG" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ14RdH" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
            <node concept="37vLTw" id="3x5dqQ14RdI" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ14RcX" resolve="defaults" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ14RdJ" role="37wK5m">
              <property role="Xl_RC" value="vmOptions64" />
            </node>
            <node concept="Xl_RD" id="3x5dqQ14RdK" role="37wK5m">
              <property role="Xl_RC" value="-Xmx2g -Dfeature=new" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ14RdL" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ14RdM" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12ki1" resolve="reset" />
            <node concept="37vLTw" id="3x5dqQ14RdN" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ14RcT" resolve="script" />
            </node>
            <node concept="37vLTw" id="3x5dqQ14RdO" role="37wK5m">
              <ref role="3cqZAo" node="3x5dqQ14RcX" resolve="defaults" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3x5dqQ14RdQ" role="3cqZAp">
          <node concept="3cpWsn" id="3x5dqQ14RdP" role="3cpWs9">
            <property role="TrG5h" value="actual" />
            <node concept="3uibUv" id="3x5dqQ14RdR" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~List" resolve="List" />
              <node concept="3uibUv" id="3x5dqQ14RdS" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
            </node>
            <node concept="1rXfSq" id="3x5dqQ14RdT" role="33vP2m">
              <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
              <node concept="37vLTw" id="3x5dqQ14RdU" role="37wK5m">
                <ref role="3cqZAo" node="3x5dqQ14RcT" resolve="script" />
              </node>
              <node concept="Xl_RD" id="3x5dqQ14RdV" role="37wK5m">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ14RdW" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ14RdX" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
            <node concept="3clFbC" id="3x5dqQ14RdY" role="37wK5m">
              <node concept="2OqwBi" id="3x5dqQ14Rl_" role="3uHU7B">
                <node concept="37vLTw" id="3x5dqQ14Ri5" role="2Oq$k0">
                  <ref role="3cqZAo" node="3x5dqQ14RdP" resolve="actual" />
                </node>
                <node concept="liA8E" id="3x5dqQ14RlA" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                </node>
              </node>
              <node concept="3cmrfG" id="3x5dqQ14Re0" role="3uHU7w">
                <property role="3cmrfH" value="4" />
              </node>
            </node>
            <node concept="Xl_RD" id="3x5dqQ14Re1" role="37wK5m">
              <property role="Xl_RC" value="Options are missing" />
            </node>
          </node>
        </node>
        <node concept="1DcWWT" id="3x5dqQ14Re2" role="3cqZAp">
          <node concept="37vLTw" id="3x5dqQ14Req" role="1DdaDG">
            <ref role="3cqZAo" node="3x5dqQ14RdP" resolve="actual" />
          </node>
          <node concept="3cpWsn" id="3x5dqQ14Ren" role="1Duv9x">
            <property role="TrG5h" value="node" />
            <node concept="3uibUv" id="3x5dqQ14Rep" role="1tU5fm">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
          </node>
          <node concept="3clFbS" id="3x5dqQ14Re4" role="2LFqv$">
            <node concept="3clFbF" id="3x5dqQ14Re5" role="3cqZAp">
              <node concept="1rXfSq" id="3x5dqQ14Re6" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                <node concept="1Wc70l" id="3x5dqQ14Re7" role="37wK5m">
                  <node concept="1Wc70l" id="3x5dqQ14Re8" role="3uHU7B">
                    <node concept="1Wc70l" id="3x5dqQ14Re9" role="3uHU7B">
                      <node concept="3y3z36" id="3x5dqQ14Rea" role="3uHU7B">
                        <node concept="37vLTw" id="3x5dqQ14Reb" role="3uHU7B">
                          <ref role="3cqZAo" node="3x5dqQ14Ren" resolve="node" />
                        </node>
                        <node concept="37vLTw" id="3x5dqQ14Rec" role="3uHU7w">
                          <ref role="3cqZAo" node="3x5dqQ14Rd1" resolve="first" />
                        </node>
                      </node>
                      <node concept="3y3z36" id="3x5dqQ14Red" role="3uHU7w">
                        <node concept="37vLTw" id="3x5dqQ14Ree" role="3uHU7B">
                          <ref role="3cqZAo" node="3x5dqQ14Ren" resolve="node" />
                        </node>
                        <node concept="37vLTw" id="3x5dqQ14Ref" role="3uHU7w">
                          <ref role="3cqZAo" node="3x5dqQ14Rd8" resolve="second" />
                        </node>
                      </node>
                    </node>
                    <node concept="3y3z36" id="3x5dqQ14Reg" role="3uHU7w">
                      <node concept="37vLTw" id="3x5dqQ14Reh" role="3uHU7B">
                        <ref role="3cqZAo" node="3x5dqQ14Ren" resolve="node" />
                      </node>
                      <node concept="37vLTw" id="3x5dqQ14Rei" role="3uHU7w">
                        <ref role="3cqZAo" node="3x5dqQ14Rdf" resolve="unknown" />
                      </node>
                    </node>
                  </node>
                  <node concept="3y3z36" id="3x5dqQ14Rej" role="3uHU7w">
                    <node concept="37vLTw" id="3x5dqQ14Rek" role="3uHU7B">
                      <ref role="3cqZAo" node="3x5dqQ14Ren" resolve="node" />
                    </node>
                    <node concept="37vLTw" id="3x5dqQ14Rel" role="3uHU7w">
                      <ref role="3cqZAo" node="3x5dqQ14Rdm" resolve="compound" />
                    </node>
                  </node>
                </node>
                <node concept="Xl_RD" id="3x5dqQ14Rem" role="37wK5m">
                  <property role="Xl_RC" value="Ambiguous or unknown option was matched heuristically" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ14Rer" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ14Res" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
            <node concept="1Wc70l" id="3x5dqQ14Ret" role="37wK5m">
              <node concept="2OqwBi" id="3x5dqQ14Ril" role="3uHU7B">
                <node concept="Xl_RD" id="3x5dqQ14Rev" role="2Oq$k0">
                  <property role="Xl_RC" value="-Dfeature=new1" />
                </node>
                <node concept="liA8E" id="3x5dqQ14Rim" role="2OqNvi">
                  <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                  <node concept="1rXfSq" id="3x5dqQ14Rin" role="37wK5m">
                    <ref role="37wK5l" node="3x5dqQ12kgY" resolve="value" />
                    <node concept="2OqwBi" id="3x5dqQ14Rod" role="37wK5m">
                      <node concept="37vLTw" id="3x5dqQ14RlD" role="2Oq$k0">
                        <ref role="3cqZAo" node="3x5dqQ14RdP" resolve="actual" />
                      </node>
                      <node concept="liA8E" id="3x5dqQ14Roe" role="2OqNvi">
                        <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                        <node concept="3cmrfG" id="3x5dqQ14Rof" role="37wK5m">
                          <property role="3cmrfH" value="0" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="2OqwBi" id="3x5dqQ14RiC" role="3uHU7w">
                <node concept="Xl_RD" id="3x5dqQ14Re$" role="2Oq$k0">
                  <property role="Xl_RC" value="-Dfeature=new2" />
                </node>
                <node concept="liA8E" id="3x5dqQ14RiD" role="2OqNvi">
                  <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                  <node concept="1rXfSq" id="3x5dqQ14RiE" role="37wK5m">
                    <ref role="37wK5l" node="3x5dqQ12kgY" resolve="value" />
                    <node concept="2OqwBi" id="3x5dqQ14Rqy" role="37wK5m">
                      <node concept="37vLTw" id="3x5dqQ14RlI" role="2Oq$k0">
                        <ref role="3cqZAo" node="3x5dqQ14RdP" resolve="actual" />
                      </node>
                      <node concept="liA8E" id="3x5dqQ14Rqz" role="2OqNvi">
                        <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                        <node concept="3cmrfG" id="3x5dqQ14Rq$" role="37wK5m">
                          <property role="3cmrfH" value="1" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="Xl_RD" id="3x5dqQ14ReC" role="37wK5m">
              <property role="Xl_RC" value="Default order was lost" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ14ReD" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ14ReE" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
            <node concept="2OqwBi" id="3x5dqQ14RiV" role="37wK5m">
              <node concept="Xl_RD" id="3x5dqQ14ReG" role="2Oq$k0">
                <property role="Xl_RC" value="--custom=new" />
              </node>
              <node concept="liA8E" id="3x5dqQ14RiW" role="2OqNvi">
                <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                <node concept="1rXfSq" id="3x5dqQ14RiX" role="37wK5m">
                  <ref role="37wK5l" node="3x5dqQ12kgY" resolve="value" />
                  <node concept="2OqwBi" id="3x5dqQ14RsR" role="37wK5m">
                    <node concept="37vLTw" id="3x5dqQ14RlN" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ14RdP" resolve="actual" />
                    </node>
                    <node concept="liA8E" id="3x5dqQ14RsS" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                      <node concept="3cmrfG" id="3x5dqQ14RsT" role="37wK5m">
                        <property role="3cmrfH" value="2" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="Xl_RD" id="3x5dqQ14ReK" role="37wK5m">
              <property role="Xl_RC" value="Unknown option value differs from defaults" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3x5dqQ14ReL" role="3cqZAp">
          <node concept="1rXfSq" id="3x5dqQ14ReM" role="3clFbG">
            <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
            <node concept="2OqwBi" id="3x5dqQ14Rje" role="37wK5m">
              <node concept="Xl_RD" id="3x5dqQ14ReO" role="2Oq$k0">
                <property role="Xl_RC" value="-Xmx2g -Dfeature=new" />
              </node>
              <node concept="liA8E" id="3x5dqQ14Rjf" role="2OqNvi">
                <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                <node concept="1rXfSq" id="3x5dqQ14Rjg" role="37wK5m">
                  <ref role="37wK5l" node="3x5dqQ12kgY" resolve="value" />
                  <node concept="2OqwBi" id="3x5dqQ14Rvc" role="37wK5m">
                    <node concept="37vLTw" id="3x5dqQ14RlS" role="2Oq$k0">
                      <ref role="3cqZAo" node="3x5dqQ14RdP" resolve="actual" />
                    </node>
                    <node concept="liA8E" id="3x5dqQ14Rvd" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                      <node concept="3cmrfG" id="3x5dqQ14Rve" role="37wK5m">
                        <property role="3cmrfH" value="3" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="Xl_RD" id="3x5dqQ14ReS" role="37wK5m">
              <property role="Xl_RC" value="Compound option value differs from defaults" />
            </node>
          </node>
        </node>
        <node concept="1DcWWT" id="2j4CTjg$D0w" role="3cqZAp">
          <node concept="2ShNRf" id="2j4CTjg$D1q" role="1DdaDG">
            <node concept="3g6Rrh" id="2j4CTjg$D1p" role="2ShVmc">
              <node concept="Xl_RD" id="2j4CTjg$D1n" role="3g7hyw">
                <property role="Xl_RC" value="vmOptions64" />
              </node>
              <node concept="Xl_RD" id="2j4CTjg$D1o" role="3g7hyw">
                <property role="Xl_RC" value="additionalJvmOptions" />
              </node>
              <node concept="3uibUv" id="2j4CTjg$D1m" role="3g7fb8">
                <ref role="3uigEE" to="wyt6:~String" resolve="String" />
              </node>
            </node>
          </node>
          <node concept="3cpWsn" id="2j4CTjg$D1j" role="1Duv9x">
            <property role="TrG5h" value="name" />
            <node concept="3uibUv" id="2j4CTjg$D1l" role="1tU5fm">
              <ref role="3uigEE" to="wyt6:~String" resolve="String" />
            </node>
          </node>
          <node concept="3clFbS" id="2j4CTjg$D0y" role="2LFqv$">
            <node concept="3cpWs8" id="2j4CTjg$D0$" role="3cqZAp">
              <node concept="3cpWsn" id="2j4CTjg$D0z" role="3cpWs9">
                <property role="TrG5h" value="singleScript" />
                <node concept="3uibUv" id="2j4CTjg$D0_" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="2j4CTjg$D0A" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="2j4CTjg$D0C" role="3cqZAp">
              <node concept="3cpWsn" id="2j4CTjg$D0B" role="3cpWs9">
                <property role="TrG5h" value="splitDefaults" />
                <node concept="3uibUv" id="2j4CTjg$D0D" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="2j4CTjg$D0E" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kdu" resolve="script" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="2j4CTjg$D0G" role="3cqZAp">
              <node concept="3cpWsn" id="2j4CTjg$D0F" role="3cpWs9">
                <property role="TrG5h" value="original" />
                <node concept="3uibUv" id="2j4CTjg$D0H" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
                <node concept="1rXfSq" id="2j4CTjg$D0I" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                  <node concept="37vLTw" id="2j4CTjg$D0J" role="37wK5m">
                    <ref role="3cqZAo" node="2j4CTjg$D0z" resolve="singleScript" />
                  </node>
                  <node concept="37vLTw" id="2j4CTjg$D0K" role="37wK5m">
                    <ref role="3cqZAo" node="2j4CTjg$D1j" resolve="name" />
                  </node>
                  <node concept="Xl_RD" id="2j4CTjg$D0L" role="37wK5m">
                    <property role="Xl_RC" value="-Dfeature=old" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="2j4CTjg$D0M" role="3cqZAp">
              <node concept="1rXfSq" id="2j4CTjg$D0N" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                <node concept="37vLTw" id="2j4CTjg$D0O" role="37wK5m">
                  <ref role="3cqZAo" node="2j4CTjg$D0B" resolve="splitDefaults" />
                </node>
                <node concept="37vLTw" id="2j4CTjg$D0P" role="37wK5m">
                  <ref role="3cqZAo" node="2j4CTjg$D1j" resolve="name" />
                </node>
                <node concept="Xl_RD" id="2j4CTjg$D0Q" role="37wK5m">
                  <property role="Xl_RC" value="-Dfeature=new1" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="2j4CTjg$D0R" role="3cqZAp">
              <node concept="1rXfSq" id="2j4CTjg$D0S" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12kfx" resolve="item" />
                <node concept="37vLTw" id="2j4CTjg$D0T" role="37wK5m">
                  <ref role="3cqZAo" node="2j4CTjg$D0B" resolve="splitDefaults" />
                </node>
                <node concept="37vLTw" id="2j4CTjg$D0U" role="37wK5m">
                  <ref role="3cqZAo" node="2j4CTjg$D1j" resolve="name" />
                </node>
                <node concept="Xl_RD" id="2j4CTjg$D0V" role="37wK5m">
                  <property role="Xl_RC" value="-Dfeature=new2" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="2j4CTjg$D0W" role="3cqZAp">
              <node concept="1rXfSq" id="2j4CTjg$D0X" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12ki1" resolve="reset" />
                <node concept="37vLTw" id="2j4CTjg$D0Y" role="37wK5m">
                  <ref role="3cqZAo" node="2j4CTjg$D0z" resolve="singleScript" />
                </node>
                <node concept="37vLTw" id="2j4CTjg$D0Z" role="37wK5m">
                  <ref role="3cqZAo" node="2j4CTjg$D0B" resolve="splitDefaults" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="2j4CTjg$D11" role="3cqZAp">
              <node concept="3cpWsn" id="2j4CTjg$D10" role="3cpWs9">
                <property role="TrG5h" value="split" />
                <node concept="3uibUv" id="2j4CTjg$D12" role="1tU5fm">
                  <ref role="3uigEE" to="33ny:~List" resolve="List" />
                  <node concept="3uibUv" id="2j4CTjg$D13" role="11_B2D">
                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                  </node>
                </node>
                <node concept="1rXfSq" id="2j4CTjg$D14" role="33vP2m">
                  <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                  <node concept="37vLTw" id="2j4CTjg$D15" role="37wK5m">
                    <ref role="3cqZAo" node="2j4CTjg$D0z" resolve="singleScript" />
                  </node>
                  <node concept="37vLTw" id="2j4CTjg$D16" role="37wK5m">
                    <ref role="3cqZAo" node="2j4CTjg$D1j" resolve="name" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="2j4CTjg$D17" role="3cqZAp">
              <node concept="1rXfSq" id="2j4CTjg$D18" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                <node concept="3clFbC" id="2j4CTjg$D19" role="37wK5m">
                  <node concept="2OqwBi" id="2j4CTjg$EhX" role="3uHU7B">
                    <node concept="37vLTw" id="2j4CTjg$Ef$" role="2Oq$k0">
                      <ref role="3cqZAo" node="2j4CTjg$D10" resolve="split" />
                    </node>
                    <node concept="liA8E" id="2j4CTjg$EhY" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                    </node>
                  </node>
                  <node concept="3cmrfG" id="2j4CTjg$D1b" role="3uHU7w">
                    <property role="3cmrfH" value="2" />
                  </node>
                </node>
                <node concept="Xl_RD" id="2j4CTjg$D1c" role="37wK5m">
                  <property role="Xl_RC" value="Default entries were lost" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="2j4CTjg$D1d" role="3cqZAp">
              <node concept="1rXfSq" id="2j4CTjg$D1e" role="3clFbG">
                <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                <node concept="3fqX7Q" id="2j4CTjg$D1f" role="37wK5m">
                  <node concept="2OqwBi" id="2j4CTjg$Ekh" role="3fr31v">
                    <node concept="37vLTw" id="2j4CTjg$EfC" role="2Oq$k0">
                      <ref role="3cqZAo" node="2j4CTjg$D10" resolve="split" />
                    </node>
                    <node concept="liA8E" id="2j4CTjg$Eki" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.contains(java.lang.Object)" resolve="contains" />
                      <node concept="37vLTw" id="2j4CTjg$Ekj" role="37wK5m">
                        <ref role="3cqZAo" node="2j4CTjg$D0F" resolve="original" />
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="Xl_RD" id="2j4CTjg$D1i" role="37wK5m">
                  <property role="Xl_RC" value="Key is ambiguous among defaults: original node must not be reused" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="3x5dqQ14ReT" role="1B3o_S" />
      <node concept="3cqZAl" id="3x5dqQ14ReU" role="3clF45" />
    </node>
    <node concept="2YIFZL" id="2j4CTjgJHAh" role="jymVt">
      <property role="TrG5h" value="prepareIntention" />
      <node concept="37vLTG" id="2j4CTjgJHAi" role="3clF46">
        <property role="TrG5h" value="editor" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="2j4CTjgJHAj" role="1tU5fm">
          <ref role="3uigEE" to="exr9:~EditorComponent" resolve="EditorComponent" />
        </node>
      </node>
      <node concept="3uibUv" id="2j4CTjgJHAk" role="Sfmx6">
        <ref role="3uigEE" to="wyt6:~Exception" resolve="Exception" />
      </node>
      <node concept="3clFbS" id="2j4CTjgJHAl" role="3clF47">
        <node concept="3cpWs8" id="2j4CTjgJHAn" role="3cqZAp">
          <node concept="3cpWsn" id="2j4CTjgJHAm" role="3cpWs9">
            <property role="3TUv4t" value="true" />
            <property role="TrG5h" value="originals" />
            <node concept="3uibUv" id="2j4CTjgJHAo" role="1tU5fm">
              <ref role="3uigEE" to="33ny:~List" resolve="List" />
              <node concept="3uibUv" id="2j4CTjgJHAp" role="11_B2D">
                <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
              </node>
            </node>
            <node concept="2ShNRf" id="2j4CTjgJHFJ" role="33vP2m">
              <node concept="1pGfFk" id="2j4CTjgJHFO" role="2ShVmc">
                <property role="373rjd" value="true" />
                <ref role="37wK5l" to="33ny:~ArrayList.&lt;init&gt;()" resolve="ArrayList" />
                <node concept="3uibUv" id="2j4CTjgJHFP" role="1pMfVU">
                  <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="2j4CTjgJHAs" role="3cqZAp">
          <node concept="2YIFZM" id="2j4CTjgJHFS" role="3clFbG">
            <ref role="1Pybhc" to="dxuu:~SwingUtilities" resolve="SwingUtilities" />
            <ref role="37wK5l" to="dxuu:~SwingUtilities.invokeAndWait(java.lang.Runnable)" resolve="invokeAndWait" />
            <node concept="1bVj0M" id="2j4CTjgJHFT" role="37wK5m">
              <node concept="3clFbS" id="2j4CTjgJHFU" role="1bW5cS">
                <node concept="3clFbF" id="2j4CTjgJHFV" role="3cqZAp">
                  <node concept="2OqwBi" id="2j4CTjgJIR7" role="3clFbG">
                    <node concept="2OqwBi" id="2j4CTjgJIPX" role="2Oq$k0">
                      <node concept="2OqwBi" id="2j4CTjgJIKb" role="2Oq$k0">
                        <node concept="2OqwBi" id="2j4CTjgJIoy" role="2Oq$k0">
                          <node concept="37vLTw" id="2j4CTjgJHIP" role="2Oq$k0">
                            <ref role="3cqZAo" node="2j4CTjgJHAi" resolve="editor" />
                          </node>
                          <node concept="liA8E" id="2j4CTjgJIoz" role="2OqNvi">
                            <ref role="37wK5l" to="exr9:~EditorComponent.getEditorContext()" resolve="getEditorContext" />
                          </node>
                        </node>
                        <node concept="liA8E" id="2j4CTjgJIKc" role="2OqNvi">
                          <ref role="37wK5l" to="exr9:~EditorContext.getRepository()" resolve="getRepository" />
                        </node>
                      </node>
                      <node concept="liA8E" id="2j4CTjgJIPY" role="2OqNvi">
                        <ref role="37wK5l" to="lui2:~SRepository.getModelAccess()" resolve="getModelAccess" />
                      </node>
                    </node>
                    <node concept="liA8E" id="2j4CTjgJIR8" role="2OqNvi">
                      <ref role="37wK5l" to="lui2:~ModelAccess.executeCommand(java.lang.Runnable)" resolve="executeCommand" />
                      <node concept="1bVj0M" id="2j4CTjgJIR9" role="37wK5m">
                        <node concept="3clFbS" id="2j4CTjgJIRa" role="1bW5cS">
                          <node concept="9aQIb" id="2j4CTjgJIRb" role="3cqZAp">
                            <node concept="3clFbS" id="2j4CTjgJIRc" role="9aQI4">
                              <node concept="3cpWs8" id="2j4CTjgJIRd" role="3cqZAp">
                                <node concept="3cpWsn" id="2j4CTjgJIRe" role="3cpWs9">
                                  <property role="TrG5h" value="script" />
                                  <node concept="3uibUv" id="2j4CTjgJIRf" role="1tU5fm">
                                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                                  </node>
                                  <node concept="2OqwBi" id="2j4CTjgJIRg" role="33vP2m">
                                    <node concept="37vLTw" id="2j4CTjgJIRh" role="2Oq$k0">
                                      <ref role="3cqZAo" node="2j4CTjgJHAi" resolve="editor" />
                                    </node>
                                    <node concept="liA8E" id="2j4CTjgJIRi" role="2OqNvi">
                                      <ref role="37wK5l" to="exr9:~EditorComponent.getEditedNode()" resolve="getEditedNode" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                              <node concept="3cpWs8" id="2j4CTjgJIRj" role="3cqZAp">
                                <node concept="3cpWsn" id="2j4CTjgJIRk" role="3cpWs9">
                                  <property role="TrG5h" value="defaults" />
                                  <node concept="3uibUv" id="2j4CTjgJIRl" role="1tU5fm">
                                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                                  </node>
                                  <node concept="2YIFZM" id="2j4CTjgJIRm" role="33vP2m">
                                    <ref role="1Pybhc" to="ovkb:3E3V7xVhWwO" resolve="DefaultStartupScript" />
                                    <ref role="37wK5l" to="ovkb:3E3V7xVhWz5" resolve="getDefaultStartupScript" />
                                  </node>
                                </node>
                              </node>
                              <node concept="1DcWWT" id="2j4CTjgJIRn" role="3cqZAp">
                                <node concept="2ShNRf" id="2j4CTjgJIRo" role="1DdaDG">
                                  <node concept="3g6Rrh" id="2j4CTjgJIRp" role="2ShVmc">
                                    <node concept="Xl_RD" id="2j4CTjgJIRq" role="3g7hyw">
                                      <property role="Xl_RC" value="bootClasspath" />
                                    </node>
                                    <node concept="Xl_RD" id="2j4CTjgJIRr" role="3g7hyw">
                                      <property role="Xl_RC" value="extBootClasspath" />
                                    </node>
                                    <node concept="Xl_RD" id="2j4CTjgJIRs" role="3g7hyw">
                                      <property role="Xl_RC" value="vmOptions64" />
                                    </node>
                                    <node concept="Xl_RD" id="2j4CTjgJIRt" role="3g7hyw">
                                      <property role="Xl_RC" value="additionalJvmOptions" />
                                    </node>
                                    <node concept="3uibUv" id="2j4CTjgJIRu" role="3g7fb8">
                                      <ref role="3uigEE" to="wyt6:~String" resolve="String" />
                                    </node>
                                  </node>
                                </node>
                                <node concept="3cpWsn" id="2j4CTjgJIRv" role="1Duv9x">
                                  <property role="TrG5h" value="name" />
                                  <node concept="3uibUv" id="2j4CTjgJIRw" role="1tU5fm">
                                    <ref role="3uigEE" to="wyt6:~String" resolve="String" />
                                  </node>
                                </node>
                                <node concept="3clFbS" id="2j4CTjgJIRx" role="2LFqv$">
                                  <node concept="1DcWWT" id="2j4CTjgJIRy" role="3cqZAp">
                                    <node concept="2OqwBi" id="2j4CTjgJIRz" role="1DdaDG">
                                      <node concept="37vLTw" id="2j4CTjgJIR$" role="2Oq$k0">
                                        <ref role="3cqZAo" node="2j4CTjgJIRk" resolve="defaults" />
                                      </node>
                                      <node concept="liA8E" id="2j4CTjgJIR_" role="2OqNvi">
                                        <ref role="37wK5l" to="mhbf:~SNode.getChildren(org.jetbrains.mps.openapi.language.SContainmentLink)" resolve="getChildren" />
                                        <node concept="1rXfSq" id="2j4CTjgJIRA" role="37wK5m">
                                          <ref role="37wK5l" node="3x5dqQ12ke3" resolve="role" />
                                          <node concept="37vLTw" id="2j4CTjgJIRB" role="37wK5m">
                                            <ref role="3cqZAo" node="2j4CTjgJIRv" resolve="name" />
                                          </node>
                                        </node>
                                      </node>
                                    </node>
                                    <node concept="3cpWsn" id="2j4CTjgJIRC" role="1Duv9x">
                                      <property role="TrG5h" value="template" />
                                      <node concept="3uibUv" id="2j4CTjgJIRD" role="1tU5fm">
                                        <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                                      </node>
                                    </node>
                                    <node concept="3clFbS" id="2j4CTjgJIRE" role="2LFqv$">
                                      <node concept="3cpWs8" id="2j4CTjgJIRF" role="3cqZAp">
                                        <node concept="3cpWsn" id="2j4CTjgJIRG" role="3cpWs9">
                                          <property role="TrG5h" value="child" />
                                          <node concept="3uibUv" id="2j4CTjgJIRH" role="1tU5fm">
                                            <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                                          </node>
                                          <node concept="2YIFZM" id="2j4CTjgJIRI" role="33vP2m">
                                            <ref role="1Pybhc" to="i51s:~SNodeOperations" resolve="SNodeOperations" />
                                            <ref role="37wK5l" to="i51s:~SNodeOperations.copyNode(org.jetbrains.mps.openapi.model.SNode)" resolve="copyNode" />
                                            <node concept="37vLTw" id="2j4CTjgJIRJ" role="37wK5m">
                                              <ref role="3cqZAo" node="2j4CTjgJIRC" resolve="template" />
                                            </node>
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbF" id="2j4CTjgJIRK" role="3cqZAp">
                                        <node concept="2OqwBi" id="2j4CTjgJIRL" role="3clFbG">
                                          <node concept="37vLTw" id="2j4CTjgJIRM" role="2Oq$k0">
                                            <ref role="3cqZAo" node="2j4CTjgJIRe" resolve="script" />
                                          </node>
                                          <node concept="liA8E" id="2j4CTjgJIRN" role="2OqNvi">
                                            <ref role="37wK5l" to="mhbf:~SNode.addChild(org.jetbrains.mps.openapi.language.SContainmentLink,org.jetbrains.mps.openapi.model.SNode)" resolve="addChild" />
                                            <node concept="1rXfSq" id="2j4CTjgJIRO" role="37wK5m">
                                              <ref role="37wK5l" node="3x5dqQ12ke3" resolve="role" />
                                              <node concept="37vLTw" id="2j4CTjgJIRP" role="37wK5m">
                                                <ref role="3cqZAo" node="2j4CTjgJIRv" resolve="name" />
                                              </node>
                                            </node>
                                            <node concept="37vLTw" id="2j4CTjgJIRQ" role="37wK5m">
                                              <ref role="3cqZAo" node="2j4CTjgJIRG" resolve="child" />
                                            </node>
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbF" id="2j4CTjgJIRR" role="3cqZAp">
                                        <node concept="2OqwBi" id="2j4CTjgJIRS" role="3clFbG">
                                          <node concept="37vLTw" id="2j4CTjgJIRT" role="2Oq$k0">
                                            <ref role="3cqZAo" node="2j4CTjgJHAm" resolve="originals" />
                                          </node>
                                          <node concept="liA8E" id="2j4CTjgJIRU" role="2OqNvi">
                                            <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
                                            <node concept="37vLTw" id="2j4CTjgJIRV" role="37wK5m">
                                              <ref role="3cqZAo" node="2j4CTjgJIRG" resolve="child" />
                                            </node>
                                          </node>
                                        </node>
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                              <node concept="3cpWs8" id="2j4CTjgJIRW" role="3cqZAp">
                                <node concept="3cpWsn" id="2j4CTjgJIRX" role="3cpWs9">
                                  <property role="TrG5h" value="options" />
                                  <node concept="3uibUv" id="2j4CTjgJIRY" role="1tU5fm">
                                    <ref role="3uigEE" to="33ny:~List" resolve="List" />
                                    <node concept="3uibUv" id="2j4CTjgJIRZ" role="11_B2D">
                                      <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                                    </node>
                                  </node>
                                  <node concept="1rXfSq" id="2j4CTjgJIS0" role="33vP2m">
                                    <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                                    <node concept="37vLTw" id="2j4CTjgJIS1" role="37wK5m">
                                      <ref role="3cqZAo" node="2j4CTjgJIRe" resolve="script" />
                                    </node>
                                    <node concept="Xl_RD" id="2j4CTjgJIS2" role="37wK5m">
                                      <property role="Xl_RC" value="vmOptions64" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                              <node concept="3clFbF" id="2j4CTjgJIS3" role="3cqZAp">
                                <node concept="1rXfSq" id="2j4CTjgJIS4" role="3clFbG">
                                  <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                                  <node concept="3fqX7Q" id="2j4CTjgJIS5" role="37wK5m">
                                    <node concept="2OqwBi" id="2j4CTjgJIS6" role="3fr31v">
                                      <node concept="37vLTw" id="2j4CTjgJIS7" role="2Oq$k0">
                                        <ref role="3cqZAo" node="2j4CTjgJIRX" resolve="options" />
                                      </node>
                                      <node concept="liA8E" id="2j4CTjgJIS8" role="2OqNvi">
                                        <ref role="37wK5l" to="33ny:~List.isEmpty()" resolve="isEmpty" />
                                      </node>
                                    </node>
                                  </node>
                                  <node concept="Xl_RD" id="2j4CTjgJIS9" role="37wK5m">
                                    <property role="Xl_RC" value="Default VM options must not be empty" />
                                  </node>
                                </node>
                              </node>
                              <node concept="3cpWs8" id="2j4CTjgJISa" role="3cqZAp">
                                <node concept="3cpWsn" id="2j4CTjgJISb" role="3cpWs9">
                                  <property role="TrG5h" value="changed" />
                                  <node concept="3uibUv" id="2j4CTjgJISc" role="1tU5fm">
                                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                                  </node>
                                  <node concept="2OqwBi" id="2j4CTjgJISd" role="33vP2m">
                                    <node concept="37vLTw" id="2j4CTjgJISe" role="2Oq$k0">
                                      <ref role="3cqZAo" node="2j4CTjgJIRX" resolve="options" />
                                    </node>
                                    <node concept="liA8E" id="2j4CTjgJISf" role="2OqNvi">
                                      <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                                      <node concept="3cmrfG" id="2j4CTjgJISg" role="37wK5m">
                                        <property role="3cmrfH" value="0" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                              <node concept="3clFbF" id="2j4CTjgJISh" role="3cqZAp">
                                <node concept="1rXfSq" id="2j4CTjgJISi" role="3clFbG">
                                  <ref role="37wK5l" node="3x5dqQ12khc" resolve="comment" />
                                  <node concept="37vLTw" id="2j4CTjgJISj" role="37wK5m">
                                    <ref role="3cqZAo" node="2j4CTjgJISb" resolve="changed" />
                                  </node>
                                  <node concept="3fqX7Q" id="2j4CTjgJISk" role="37wK5m">
                                    <node concept="1rXfSq" id="2j4CTjgJISl" role="3fr31v">
                                      <ref role="37wK5l" node="3x5dqQ12khp" resolve="commented" />
                                      <node concept="37vLTw" id="2j4CTjgJISm" role="37wK5m">
                                        <ref role="3cqZAo" node="2j4CTjgJISb" resolve="changed" />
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
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="2j4CTjgJHBF" role="3cqZAp">
          <node concept="37vLTw" id="2j4CTjgJHBG" role="3cqZAk">
            <ref role="3cqZAo" node="2j4CTjgJHAm" resolve="originals" />
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="2j4CTjgJHBH" role="1B3o_S" />
      <node concept="3uibUv" id="2j4CTjgJHBI" role="3clF45">
        <ref role="3uigEE" to="33ny:~List" resolve="List" />
        <node concept="3uibUv" id="2j4CTjgJHBJ" role="11_B2D">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
        </node>
      </node>
    </node>
    <node concept="2YIFZL" id="2j4CTjgJHBK" role="jymVt">
      <property role="TrG5h" value="assertIntentionResult" />
      <node concept="37vLTG" id="2j4CTjgJHBL" role="3clF46">
        <property role="TrG5h" value="editor" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="2j4CTjgJHBM" role="1tU5fm">
          <ref role="3uigEE" to="exr9:~EditorComponent" resolve="EditorComponent" />
        </node>
      </node>
      <node concept="37vLTG" id="2j4CTjgJHBN" role="3clF46">
        <property role="TrG5h" value="originals" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="2j4CTjgJHBO" role="1tU5fm">
          <ref role="3uigEE" to="33ny:~List" resolve="List" />
          <node concept="3uibUv" id="2j4CTjgJHBP" role="11_B2D">
            <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          </node>
        </node>
      </node>
      <node concept="3uibUv" id="2j4CTjgJHBQ" role="Sfmx6">
        <ref role="3uigEE" to="wyt6:~Exception" resolve="Exception" />
      </node>
      <node concept="3clFbS" id="2j4CTjgJHBR" role="3clF47">
        <node concept="3clFbF" id="2j4CTjgJHBS" role="3cqZAp">
          <node concept="2YIFZM" id="2j4CTjgJHH4" role="3clFbG">
            <ref role="1Pybhc" to="dxuu:~SwingUtilities" resolve="SwingUtilities" />
            <ref role="37wK5l" to="dxuu:~SwingUtilities.invokeAndWait(java.lang.Runnable)" resolve="invokeAndWait" />
            <node concept="1bVj0M" id="2j4CTjgJHH5" role="37wK5m">
              <node concept="3clFbS" id="2j4CTjgJHH6" role="1bW5cS">
                <node concept="3clFbF" id="2j4CTjgJHH7" role="3cqZAp">
                  <node concept="2OqwBi" id="2j4CTjgJISY" role="3clFbG">
                    <node concept="2OqwBi" id="2j4CTjgJIQy" role="2Oq$k0">
                      <node concept="2OqwBi" id="2j4CTjgJIKI" role="2Oq$k0">
                        <node concept="2OqwBi" id="2j4CTjgJIwX" role="2Oq$k0">
                          <node concept="37vLTw" id="2j4CTjgJHJR" role="2Oq$k0">
                            <ref role="3cqZAo" node="2j4CTjgJHBL" resolve="editor" />
                          </node>
                          <node concept="liA8E" id="2j4CTjgJIwY" role="2OqNvi">
                            <ref role="37wK5l" to="exr9:~EditorComponent.getEditorContext()" resolve="getEditorContext" />
                          </node>
                        </node>
                        <node concept="liA8E" id="2j4CTjgJIKJ" role="2OqNvi">
                          <ref role="37wK5l" to="exr9:~EditorContext.getRepository()" resolve="getRepository" />
                        </node>
                      </node>
                      <node concept="liA8E" id="2j4CTjgJIQz" role="2OqNvi">
                        <ref role="37wK5l" to="lui2:~SRepository.getModelAccess()" resolve="getModelAccess" />
                      </node>
                    </node>
                    <node concept="liA8E" id="2j4CTjgJISZ" role="2OqNvi">
                      <ref role="37wK5l" to="lui2:~ModelAccess.runReadAction(java.lang.Runnable)" resolve="runReadAction" />
                      <node concept="1bVj0M" id="2j4CTjgJIT0" role="37wK5m">
                        <node concept="3clFbS" id="2j4CTjgJIT1" role="1bW5cS">
                          <node concept="9aQIb" id="2j4CTjgJIT2" role="3cqZAp">
                            <node concept="3clFbS" id="2j4CTjgJIT3" role="9aQI4">
                              <node concept="3cpWs8" id="2j4CTjgJIT4" role="3cqZAp">
                                <node concept="3cpWsn" id="2j4CTjgJIT5" role="3cpWs9">
                                  <property role="TrG5h" value="script" />
                                  <node concept="3uibUv" id="2j4CTjgJIT6" role="1tU5fm">
                                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                                  </node>
                                  <node concept="2OqwBi" id="2j4CTjgJIT7" role="33vP2m">
                                    <node concept="37vLTw" id="2j4CTjgJIT8" role="2Oq$k0">
                                      <ref role="3cqZAo" node="2j4CTjgJHBL" resolve="editor" />
                                    </node>
                                    <node concept="liA8E" id="2j4CTjgJIT9" role="2OqNvi">
                                      <ref role="37wK5l" to="exr9:~EditorComponent.getEditedNode()" resolve="getEditedNode" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                              <node concept="3cpWs8" id="2j4CTjgJITa" role="3cqZAp">
                                <node concept="3cpWsn" id="2j4CTjgJITb" role="3cpWs9">
                                  <property role="TrG5h" value="defaults" />
                                  <node concept="3uibUv" id="2j4CTjgJITc" role="1tU5fm">
                                    <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                                  </node>
                                  <node concept="2YIFZM" id="2j4CTjgJITd" role="33vP2m">
                                    <ref role="1Pybhc" to="ovkb:3E3V7xVhWwO" resolve="DefaultStartupScript" />
                                    <ref role="37wK5l" to="ovkb:3E3V7xVhWz5" resolve="getDefaultStartupScript" />
                                  </node>
                                </node>
                              </node>
                              <node concept="3cpWs8" id="2j4CTjgJITe" role="3cqZAp">
                                <node concept="3cpWsn" id="2j4CTjgJITf" role="3cpWs9">
                                  <property role="TrG5h" value="index" />
                                  <node concept="10Oyi0" id="2j4CTjgJITg" role="1tU5fm" />
                                  <node concept="3cmrfG" id="2j4CTjgJITh" role="33vP2m">
                                    <property role="3cmrfH" value="0" />
                                  </node>
                                </node>
                              </node>
                              <node concept="1DcWWT" id="2j4CTjgJITi" role="3cqZAp">
                                <node concept="2ShNRf" id="2j4CTjgJITj" role="1DdaDG">
                                  <node concept="3g6Rrh" id="2j4CTjgJITk" role="2ShVmc">
                                    <node concept="Xl_RD" id="2j4CTjgJITl" role="3g7hyw">
                                      <property role="Xl_RC" value="bootClasspath" />
                                    </node>
                                    <node concept="Xl_RD" id="2j4CTjgJITm" role="3g7hyw">
                                      <property role="Xl_RC" value="extBootClasspath" />
                                    </node>
                                    <node concept="Xl_RD" id="2j4CTjgJITn" role="3g7hyw">
                                      <property role="Xl_RC" value="vmOptions64" />
                                    </node>
                                    <node concept="Xl_RD" id="2j4CTjgJITo" role="3g7hyw">
                                      <property role="Xl_RC" value="additionalJvmOptions" />
                                    </node>
                                    <node concept="3uibUv" id="2j4CTjgJITp" role="3g7fb8">
                                      <ref role="3uigEE" to="wyt6:~String" resolve="String" />
                                    </node>
                                  </node>
                                </node>
                                <node concept="3cpWsn" id="2j4CTjgJITq" role="1Duv9x">
                                  <property role="TrG5h" value="name" />
                                  <node concept="3uibUv" id="2j4CTjgJITr" role="1tU5fm">
                                    <ref role="3uigEE" to="wyt6:~String" resolve="String" />
                                  </node>
                                </node>
                                <node concept="3clFbS" id="2j4CTjgJITs" role="2LFqv$">
                                  <node concept="3cpWs8" id="2j4CTjgJITt" role="3cqZAp">
                                    <node concept="3cpWsn" id="2j4CTjgJITu" role="3cpWs9">
                                      <property role="TrG5h" value="actual" />
                                      <node concept="3uibUv" id="2j4CTjgJITv" role="1tU5fm">
                                        <ref role="3uigEE" to="33ny:~List" resolve="List" />
                                        <node concept="3uibUv" id="2j4CTjgJITw" role="11_B2D">
                                          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                                        </node>
                                      </node>
                                      <node concept="1rXfSq" id="2j4CTjgJITx" role="33vP2m">
                                        <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                                        <node concept="37vLTw" id="2j4CTjgJITy" role="37wK5m">
                                          <ref role="3cqZAo" node="2j4CTjgJIT5" resolve="script" />
                                        </node>
                                        <node concept="37vLTw" id="2j4CTjgJITz" role="37wK5m">
                                          <ref role="3cqZAo" node="2j4CTjgJITq" resolve="name" />
                                        </node>
                                      </node>
                                    </node>
                                  </node>
                                  <node concept="3cpWs8" id="2j4CTjgJIT$" role="3cqZAp">
                                    <node concept="3cpWsn" id="2j4CTjgJIT_" role="3cpWs9">
                                      <property role="TrG5h" value="expected" />
                                      <node concept="3uibUv" id="2j4CTjgJITA" role="1tU5fm">
                                        <ref role="3uigEE" to="33ny:~List" resolve="List" />
                                        <node concept="3uibUv" id="2j4CTjgJITB" role="11_B2D">
                                          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
                                        </node>
                                      </node>
                                      <node concept="1rXfSq" id="2j4CTjgJITC" role="33vP2m">
                                        <ref role="37wK5l" node="3x5dqQ12kgo" resolve="children" />
                                        <node concept="37vLTw" id="2j4CTjgJITD" role="37wK5m">
                                          <ref role="3cqZAo" node="2j4CTjgJITb" resolve="defaults" />
                                        </node>
                                        <node concept="37vLTw" id="2j4CTjgJITE" role="37wK5m">
                                          <ref role="3cqZAo" node="2j4CTjgJITq" resolve="name" />
                                        </node>
                                      </node>
                                    </node>
                                  </node>
                                  <node concept="3clFbF" id="2j4CTjgJITF" role="3cqZAp">
                                    <node concept="1rXfSq" id="2j4CTjgJITG" role="3clFbG">
                                      <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                                      <node concept="3clFbC" id="2j4CTjgJITH" role="37wK5m">
                                        <node concept="2OqwBi" id="2j4CTjgJITI" role="3uHU7B">
                                          <node concept="37vLTw" id="2j4CTjgJITJ" role="2Oq$k0">
                                            <ref role="3cqZAo" node="2j4CTjgJITu" resolve="actual" />
                                          </node>
                                          <node concept="liA8E" id="2j4CTjgJITK" role="2OqNvi">
                                            <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                                          </node>
                                        </node>
                                        <node concept="2OqwBi" id="2j4CTjgJITL" role="3uHU7w">
                                          <node concept="37vLTw" id="2j4CTjgJITM" role="2Oq$k0">
                                            <ref role="3cqZAo" node="2j4CTjgJIT_" resolve="expected" />
                                          </node>
                                          <node concept="liA8E" id="2j4CTjgJITN" role="2OqNvi">
                                            <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="Xl_RD" id="2j4CTjgJITO" role="37wK5m">
                                        <property role="Xl_RC" value="Reset intention changed list size" />
                                      </node>
                                    </node>
                                  </node>
                                  <node concept="1Dw8fO" id="2j4CTjgJITP" role="3cqZAp">
                                    <node concept="3cpWsn" id="2j4CTjgJITQ" role="1Duv9x">
                                      <property role="TrG5h" value="i" />
                                      <node concept="10Oyi0" id="2j4CTjgJITR" role="1tU5fm" />
                                      <node concept="3cmrfG" id="2j4CTjgJITS" role="33vP2m">
                                        <property role="3cmrfH" value="0" />
                                      </node>
                                    </node>
                                    <node concept="3eOVzh" id="2j4CTjgJITT" role="1Dwp0S">
                                      <node concept="37vLTw" id="2j4CTjgJITU" role="3uHU7B">
                                        <ref role="3cqZAo" node="2j4CTjgJITQ" resolve="i" />
                                      </node>
                                      <node concept="2OqwBi" id="2j4CTjgJITV" role="3uHU7w">
                                        <node concept="37vLTw" id="2j4CTjgJITW" role="2Oq$k0">
                                          <ref role="3cqZAo" node="2j4CTjgJITu" resolve="actual" />
                                        </node>
                                        <node concept="liA8E" id="2j4CTjgJITX" role="2OqNvi">
                                          <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                                        </node>
                                      </node>
                                    </node>
                                    <node concept="3uNrnE" id="2j4CTjgJITY" role="1Dwrff">
                                      <node concept="37vLTw" id="2j4CTjgJITZ" role="2$L3a6">
                                        <ref role="3cqZAo" node="2j4CTjgJITQ" resolve="i" />
                                      </node>
                                    </node>
                                    <node concept="3clFbS" id="2j4CTjgJIU0" role="2LFqv$">
                                      <node concept="3clFbF" id="2j4CTjgJIU1" role="3cqZAp">
                                        <node concept="1rXfSq" id="2j4CTjgJIU2" role="3clFbG">
                                          <ref role="37wK5l" node="3x5dqQ12khN" resolve="same" />
                                          <node concept="2OqwBi" id="2j4CTjgJIU3" role="37wK5m">
                                            <node concept="37vLTw" id="2j4CTjgJIU4" role="2Oq$k0">
                                              <ref role="3cqZAo" node="2j4CTjgJHBN" resolve="originals" />
                                            </node>
                                            <node concept="liA8E" id="2j4CTjgJIU5" role="2OqNvi">
                                              <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                                              <node concept="3uNrnE" id="2j4CTjgJIU6" role="37wK5m">
                                                <node concept="37vLTw" id="2j4CTjgJIU7" role="2$L3a6">
                                                  <ref role="3cqZAo" node="2j4CTjgJITf" resolve="index" />
                                                </node>
                                              </node>
                                            </node>
                                          </node>
                                          <node concept="2OqwBi" id="2j4CTjgJIU8" role="37wK5m">
                                            <node concept="37vLTw" id="2j4CTjgJIU9" role="2Oq$k0">
                                              <ref role="3cqZAo" node="2j4CTjgJITu" resolve="actual" />
                                            </node>
                                            <node concept="liA8E" id="2j4CTjgJIUa" role="2OqNvi">
                                              <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                                              <node concept="37vLTw" id="2j4CTjgJIUb" role="37wK5m">
                                                <ref role="3cqZAo" node="2j4CTjgJITQ" resolve="i" />
                                              </node>
                                            </node>
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbF" id="2j4CTjgJIUc" role="3cqZAp">
                                        <node concept="1rXfSq" id="2j4CTjgJIUd" role="3clFbG">
                                          <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                                          <node concept="2OqwBi" id="2j4CTjgJIUe" role="37wK5m">
                                            <node concept="2ShNRf" id="2j4CTjgJIUf" role="2Oq$k0">
                                              <node concept="1pGfFk" id="2j4CTjgJIUg" role="2ShVmc">
                                                <ref role="37wK5l" to="w1kc:~SNodeMatcher.&lt;init&gt;()" resolve="SNodeMatcher" />
                                              </node>
                                            </node>
                                            <node concept="liA8E" id="2j4CTjgJIUh" role="2OqNvi">
                                              <ref role="37wK5l" to="w1kc:~SNodeMatcher.match(org.jetbrains.mps.openapi.model.SNode,org.jetbrains.mps.openapi.model.SNode)" resolve="match" />
                                              <node concept="2OqwBi" id="2j4CTjgJIUi" role="37wK5m">
                                                <node concept="37vLTw" id="2j4CTjgJIUj" role="2Oq$k0">
                                                  <ref role="3cqZAo" node="2j4CTjgJITu" resolve="actual" />
                                                </node>
                                                <node concept="liA8E" id="2j4CTjgJIUk" role="2OqNvi">
                                                  <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                                                  <node concept="37vLTw" id="2j4CTjgJIUl" role="37wK5m">
                                                    <ref role="3cqZAo" node="2j4CTjgJITQ" resolve="i" />
                                                  </node>
                                                </node>
                                              </node>
                                              <node concept="2OqwBi" id="2j4CTjgJIUm" role="37wK5m">
                                                <node concept="37vLTw" id="2j4CTjgJIUn" role="2Oq$k0">
                                                  <ref role="3cqZAo" node="2j4CTjgJIT_" resolve="expected" />
                                                </node>
                                                <node concept="liA8E" id="2j4CTjgJIUo" role="2OqNvi">
                                                  <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                                                  <node concept="37vLTw" id="2j4CTjgJIUp" role="37wK5m">
                                                    <ref role="3cqZAo" node="2j4CTjgJITQ" resolve="i" />
                                                  </node>
                                                </node>
                                              </node>
                                            </node>
                                          </node>
                                          <node concept="Xl_RD" id="2j4CTjgJIUq" role="37wK5m">
                                            <property role="Xl_RC" value="Reset intention did not restore default settings" />
                                          </node>
                                        </node>
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                              <node concept="3clFbF" id="2j4CTjgJIUr" role="3cqZAp">
                                <node concept="1rXfSq" id="2j4CTjgJIUs" role="3clFbG">
                                  <ref role="37wK5l" node="3x5dqQ12khz" resolve="require" />
                                  <node concept="3clFbC" id="2j4CTjgJIUt" role="37wK5m">
                                    <node concept="37vLTw" id="2j4CTjgJIUu" role="3uHU7B">
                                      <ref role="3cqZAo" node="2j4CTjgJITf" resolve="index" />
                                    </node>
                                    <node concept="2OqwBi" id="2j4CTjgJIUv" role="3uHU7w">
                                      <node concept="37vLTw" id="2j4CTjgJIUw" role="2Oq$k0">
                                        <ref role="3cqZAo" node="2j4CTjgJHBN" resolve="originals" />
                                      </node>
                                      <node concept="liA8E" id="2j4CTjgJIUx" role="2OqNvi">
                                        <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                                      </node>
                                    </node>
                                  </node>
                                  <node concept="Xl_RD" id="2j4CTjgJIUy" role="37wK5m">
                                    <property role="Xl_RC" value="Reset intention lost existing nodes" />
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
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="2j4CTjgJHDl" role="1B3o_S" />
      <node concept="3cqZAl" id="2j4CTjgJHDm" role="3clF45" />
    </node>
  </node>
  <node concept="1lH9Xt" id="3x5dqQ15TUM">
    <property role="3DII0k" value="2hh8MJdVwqX/command" />
    <property role="TrG5h" value="ResetStartupScriptTest" />
    <node concept="1LZb2c" id="3x5dqQ15TUN" role="1SL9yI">
      <property role="TrG5h" value="preservesUnchangedNodesInAllLists" />
      <node concept="3cqZAl" id="3x5dqQ15TUP" role="3clF45" />
      <node concept="3clFbS" id="3x5dqQ15TUQ" role="3clF47">
        <node concept="3clFbF" id="3x5dqQ15TUR" role="3cqZAp">
          <node concept="2YIFZM" id="3x5dqQ15TUS" role="3clFbG">
            <ref role="1Pybhc" node="3x5dqQ12kdq" resolve="StartupResetTestSupport" />
            <ref role="37wK5l" node="3x5dqQ12kid" resolve="preservesUnchangedNodesInAllLists" />
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="3x5dqQ15TUT" role="1SL9yI">
      <property role="TrG5h" value="synchronizesAddedRemovedAndReorderedClasspath" />
      <node concept="3cqZAl" id="3x5dqQ15TUV" role="3clF45" />
      <node concept="3clFbS" id="3x5dqQ15TUW" role="3clF47">
        <node concept="3clFbF" id="3x5dqQ15TUX" role="3cqZAp">
          <node concept="2YIFZM" id="3x5dqQ15TUY" role="3clFbG">
            <ref role="1Pybhc" node="3x5dqQ12kdq" resolve="StartupResetTestSupport" />
            <ref role="37wK5l" node="3x5dqQ12kjW" resolve="synchronizesAddedRemovedAndReorderedClasspath" />
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="3x5dqQ15TUZ" role="1SL9yI">
      <property role="TrG5h" value="preservesNodesWhenVmValuesChange" />
      <node concept="3cqZAl" id="3x5dqQ15TV1" role="3clF45" />
      <node concept="3clFbS" id="3x5dqQ15TV2" role="3clF47">
        <node concept="3clFbF" id="3x5dqQ15TV3" role="3cqZAp">
          <node concept="2YIFZM" id="3x5dqQ15TV4" role="3clFbG">
            <ref role="1Pybhc" node="3x5dqQ12kdq" resolve="StartupResetTestSupport" />
            <ref role="37wK5l" node="3x5dqQ12km6" resolve="preservesNodesWhenVmValuesChange" />
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="3x5dqQ15TV5" role="1SL9yI">
      <property role="TrG5h" value="reservesExactMatchesBeforeMatchingChangedDuplicates" />
      <node concept="3cqZAl" id="3x5dqQ15TV7" role="3clF45" />
      <node concept="3clFbS" id="3x5dqQ15TV8" role="3clF47">
        <node concept="3clFbF" id="3x5dqQ15TV9" role="3cqZAp">
          <node concept="2YIFZM" id="3x5dqQ15TVa" role="3clFbG">
            <ref role="1Pybhc" node="3x5dqQ12kdq" resolve="StartupResetTestSupport" />
            <ref role="37wK5l" node="3x5dqQ12ko2" resolve="reservesExactMatchesBeforeMatchingChangedDuplicates" />
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="3x5dqQ15TVb" role="1SL9yI">
      <property role="TrG5h" value="matchesRepeatedOptionsByTheirArgumentKey" />
      <node concept="3cqZAl" id="3x5dqQ15TVd" role="3clF45" />
      <node concept="3clFbS" id="3x5dqQ15TVe" role="3clF47">
        <node concept="3clFbF" id="3x5dqQ15TVf" role="3cqZAp">
          <node concept="2YIFZM" id="3x5dqQ15TVg" role="3clFbG">
            <ref role="1Pybhc" node="3x5dqQ12kdq" resolve="StartupResetTestSupport" />
            <ref role="37wK5l" node="3x5dqQ12kpr" resolve="matchesRepeatedOptionsByTheirArgumentKey" />
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="3x5dqQ15TVh" role="1SL9yI">
      <property role="TrG5h" value="resetsCommentsAndIsIdempotent" />
      <node concept="3cqZAl" id="3x5dqQ15TVj" role="3clF45" />
      <node concept="3clFbS" id="3x5dqQ15TVk" role="3clF47">
        <node concept="3clFbF" id="3x5dqQ15TVl" role="3cqZAp">
          <node concept="2YIFZM" id="3x5dqQ15TVm" role="3clFbG">
            <ref role="1Pybhc" node="3x5dqQ12kdq" resolve="StartupResetTestSupport" />
            <ref role="37wK5l" node="3x5dqQ12kqO" resolve="resetsCommentsAndIsIdempotent" />
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="3x5dqQ15TVn" role="1SL9yI">
      <property role="TrG5h" value="leavesAmbiguousAndUnknownOptionsUnpaired" />
      <node concept="3cqZAl" id="3x5dqQ15TVp" role="3clF45" />
      <node concept="3clFbS" id="3x5dqQ15TVq" role="3clF47">
        <node concept="3clFbF" id="3x5dqQ15TVr" role="3cqZAp">
          <node concept="2YIFZM" id="3x5dqQ15TVs" role="3clFbG">
            <ref role="1Pybhc" node="3x5dqQ12kdq" resolve="StartupResetTestSupport" />
            <ref role="37wK5l" node="3x5dqQ14RcR" resolve="leavesAmbiguousAndUnknownOptionsUnpaired" />
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="LiM7Y" id="2j4CTjgJX1v">
    <property role="TrG5h" value="ResetStartupScriptIntentionTest" />
    <property role="3YCmrE" value="Reset startup defaults through the intention while preserving existing node identities" />
    <node concept="1qefOq" id="2j4CTjgJX1w" role="25YQCW">
      <node concept="26EafH" id="2j4CTjgJX1x" role="1qenE9">
        <property role="TrG5h" value="startup-reset-test" />
        <node concept="LIFWc" id="2j4CTjgJX1y" role="lGtFl">
          <property role="LIFWd" value="property_name" />
        </node>
      </node>
    </node>
    <node concept="3clFbS" id="2j4CTjgJX1z" role="LjaKd">
      <node concept="3cpWs8" id="2j4CTjgJX1A" role="3cqZAp">
        <node concept="3cpWsn" id="2j4CTjgJX1_" role="3cpWs9">
          <property role="TrG5h" value="editor" />
          <node concept="3uibUv" id="2j4CTjgJX1B" role="1tU5fm">
            <ref role="3uigEE" to="exr9:~EditorComponent" resolve="EditorComponent" />
          </node>
          <node concept="369mXd" id="2j4CTjgJX7S" role="33vP2m" />
        </node>
      </node>
      <node concept="3cpWs8" id="2j4CTjgJX1E" role="3cqZAp">
        <node concept="3cpWsn" id="2j4CTjgJX1D" role="3cpWs9">
          <property role="TrG5h" value="originals" />
          <node concept="3uibUv" id="2j4CTjgJX1F" role="1tU5fm">
            <ref role="3uigEE" to="33ny:~List" resolve="List" />
            <node concept="3uibUv" id="2j4CTjgJX1G" role="11_B2D">
              <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
            </node>
          </node>
          <node concept="2YIFZM" id="2j4CTjgJX1Z" role="33vP2m">
            <ref role="1Pybhc" node="3x5dqQ12kdq" resolve="StartupResetTestSupport" />
            <ref role="37wK5l" node="2j4CTjgJHAh" resolve="prepareIntention" />
            <node concept="37vLTw" id="2j4CTjgJX20" role="37wK5m">
              <ref role="3cqZAo" node="2j4CTjgJX1_" resolve="editor" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3clFbF" id="2j4CTjgJX1J" role="3cqZAp">
        <node concept="2YIFZM" id="2j4CTjgJX21" role="3clFbG">
          <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
          <ref role="37wK5l" to="rjhg:~Assert.assertTrue(java.lang.String,boolean)" resolve="assertTrue" />
          <node concept="Xl_RD" id="2j4CTjgJX22" role="37wK5m">
            <property role="Xl_RC" value="Reset intention must be applicable to changed settings" />
          </node>
          <node concept="2bRw2S" id="2j4CTjgJX7T" role="37wK5m">
            <ref role="2bRw2V" to="101:3E3V7xV8bzc" resolve="ResetStartupScript" />
          </node>
        </node>
      </node>
      <node concept="1MFPAf" id="2j4CTjgJX7U" role="3cqZAp">
        <ref role="1MFYO6" to="101:3E3V7xV8bzc" resolve="ResetStartupScript" />
      </node>
      <node concept="3clFbF" id="2j4CTjgJX1R" role="3cqZAp">
        <node concept="2YIFZM" id="2j4CTjgJX24" role="3clFbG">
          <ref role="1Pybhc" node="3x5dqQ12kdq" resolve="StartupResetTestSupport" />
          <ref role="37wK5l" node="2j4CTjgJHBK" resolve="assertIntentionResult" />
          <node concept="37vLTw" id="2j4CTjgJX25" role="37wK5m">
            <ref role="3cqZAo" node="2j4CTjgJX1_" resolve="editor" />
          </node>
          <node concept="37vLTw" id="2j4CTjgJX26" role="37wK5m">
            <ref role="3cqZAo" node="2j4CTjgJX1D" resolve="originals" />
          </node>
        </node>
      </node>
      <node concept="3clFbF" id="2j4CTjgJX1V" role="3cqZAp">
        <node concept="2YIFZM" id="2j4CTjgJX27" role="3clFbG">
          <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
          <ref role="37wK5l" to="rjhg:~Assert.assertFalse(java.lang.String,boolean)" resolve="assertFalse" />
          <node concept="Xl_RD" id="2j4CTjgJX28" role="37wK5m">
            <property role="Xl_RC" value="Reset intention must be unavailable after restoring defaults" />
          </node>
          <node concept="2bRw2S" id="2j4CTjgJX7V" role="37wK5m">
            <ref role="2bRw2V" to="101:3E3V7xV8bzc" resolve="ResetStartupScript" />
          </node>
        </node>
      </node>
    </node>
  </node>
</model>

