<?xml version="1.0" encoding="UTF-8"?>
<model ref="r:9e9ac0ea-b755-4d57-b406-d0cd74445963(jetbrains.mps.ide.httpsupport.tests.lang@tests)">
  <persistence version="9" />
  <languages>
    <use id="8585453e-6bfb-4d80-98de-b16074f1d86c" name="jetbrains.mps.lang.test" version="6" />
    <use id="f61473f9-130f-42f6-b98d-6c438812c2f6" name="jetbrains.mps.baseLanguage.unitTest" version="-1" />
    <use id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage" version="12" />
    <use id="817e4e70-961e-4a95-98a1-15e9f32231f1" name="jetbrains.mps.ide.httpsupport" version="-1" />
    <use id="443f4c36-fcf5-4eb6-9500-8d06ed259e3e" name="jetbrains.mps.baseLanguage.classifiers" version="0" />
    <use id="c7fb639f-be78-4307-89b0-b5959c3fa8c8" name="jetbrains.mps.lang.text" version="0" />
    <use id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core" version="2" />
  </languages>
  <imports>
    <import index="mhbf" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.model(MPS.OpenAPI/)" />
    <import index="lui2" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.module(MPS.OpenAPI/)" />
    <import index="vbym" ref="r:c79f1d68-0099-426e-a3a4-72db4a9f1693(jetbrains.mps.ide.httpsupport.typesystem)" />
    <import index="wyt6" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.lang(JDK/)" />
    <import index="guwi" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.io(JDK/)" />
    <import index="zf81" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.net(JDK/)" />
    <import index="9w4s" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.util(MPS.IDEA/)" />
    <import index="i7mp" ref="r:539fc94d-6594-4105-bb3c-60718c110a18(jetbrains.mps.ide.httpsupport.tests.plugin)" />
    <import index="e5vs" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:org.jetbrains.ide(MPS.IDEA/)" />
    <import index="tpeh" ref="r:00000000-0000-4000-0000-011c895902c5(jetbrains.mps.baseLanguage.typesystem)" />
    <import index="l13q" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:org.jetbrains.builtInWebServer(MPS.IDEA/)" />
    <import index="l13r" ref="b00f36f0-49b7-456c-8405-740447ebb192/java:org.jetbrains.builtInWebServer(MPS.IDEA.Modules/)" />
    <import index="8bn5" ref="r:7fa64b2e-9276-48d0-83e8-bd0a49298c05(jetbrains.mps.ide.httpsupport.nodeaccess.plugin)" />
    <import index="z1c3" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.project(MPS.Core/)" />
    <import index="w1kc" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel(MPS.Core/)" />
    <import index="33ny" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util(JDK/)" />
    <import index="3a50" ref="742f6602-5a2f-4313-aa6e-ae1cd4ffdc61/java:jetbrains.mps.ide(MPS.Platform/)" />
    <import index="rjhg" ref="49808fad-9d41-4b96-83fa-9231640f6b2b/java:org.junit(JUnit/)" />
  </imports>
  <registry>
    <language id="8585453e-6bfb-4d80-98de-b16074f1d86c" name="jetbrains.mps.lang.test">
      <concept id="2325284917965760583" name="jetbrains.mps.lang.test.structure.BeforeTestsMethod" flags="ig" index="0EjCn" />
      <concept id="1215511704609" name="jetbrains.mps.lang.test.structure.NodeWarningCheckOperation" flags="ng" index="29bkU">
        <child id="8489045168660938635" name="warningRef" index="3lydCh" />
      </concept>
      <concept id="1215603922101" name="jetbrains.mps.lang.test.structure.NodeOperationsContainer" flags="ng" index="7CXmI">
        <child id="1215604436604" name="nodeOperations" index="7EUXB" />
      </concept>
      <concept id="1215607067978" name="jetbrains.mps.lang.test.structure.CheckNodeForErrorMessagesOperation" flags="ng" index="7OXhh" />
      <concept id="7691029917083872157" name="jetbrains.mps.lang.test.structure.IRuleReference" flags="ngI" index="2u4UPC">
        <reference id="8333855927540250453" name="declaration" index="39XzEq" />
      </concept>
      <concept id="428590876651279930" name="jetbrains.mps.lang.test.structure.NodeTypeSystemErrorCheckOperation" flags="ng" index="2DdRWr" />
      <concept id="4531408400486526326" name="jetbrains.mps.lang.test.structure.WarningStatementReference" flags="ng" index="2PQEqo" />
      <concept id="1216913645126" name="jetbrains.mps.lang.test.structure.NodesTestCase" flags="lg" index="1lH9Xt">
        <property id="2616911529524314943" name="accessMode" index="3DII0k" />
        <child id="2325284917965993569" name="beforeTests" index="0EEgL" />
        <child id="1216993439383" name="methods" index="1qtyYc" />
        <child id="1217501822150" name="nodesToCheck" index="1SKRRt" />
        <child id="1217501895093" name="testMethods" index="1SL9yI" />
      </concept>
      <concept id="1216989428737" name="jetbrains.mps.lang.test.structure.TestNode" flags="ng" index="1qefOq">
        <child id="1216989461394" name="nodeToCheck" index="1qenE9" />
      </concept>
      <concept id="1210673684636" name="jetbrains.mps.lang.test.structure.TestNodeAnnotation" flags="ng" index="3xLA65" />
      <concept id="1225978065297" name="jetbrains.mps.lang.test.structure.SimpleNodeTest" flags="ng" index="1LZb2c" />
    </language>
    <language id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage">
      <concept id="1224071154655" name="jetbrains.mps.baseLanguage.structure.AsExpression" flags="nn" index="0kSF2">
        <child id="1224071154657" name="classifierType" index="0kSFW" />
        <child id="1224071154656" name="expression" index="0kSFX" />
      </concept>
      <concept id="1215693861676" name="jetbrains.mps.baseLanguage.structure.BaseAssignmentExpression" flags="nn" index="d038R">
        <child id="1068498886297" name="rValue" index="37vLTx" />
        <child id="1068498886295" name="lValue" index="37vLTJ" />
      </concept>
      <concept id="1202948039474" name="jetbrains.mps.baseLanguage.structure.InstanceMethodCallOperation" flags="nn" index="liA8E" />
      <concept id="8118189177080264853" name="jetbrains.mps.baseLanguage.structure.AlternativeType" flags="ig" index="nSUau">
        <child id="8118189177080264854" name="alternative" index="nSUat" />
      </concept>
      <concept id="1076505808687" name="jetbrains.mps.baseLanguage.structure.WhileStatement" flags="nn" index="2$JKZl">
        <child id="1076505808688" name="condition" index="2$JKZa" />
      </concept>
      <concept id="1154032098014" name="jetbrains.mps.baseLanguage.structure.AbstractLoopStatement" flags="nn" index="2LF5Ji">
        <child id="1154032183016" name="body" index="2LFqv$" />
      </concept>
      <concept id="1197027756228" name="jetbrains.mps.baseLanguage.structure.DotExpression" flags="nn" index="2OqwBi">
        <child id="1197027771414" name="operand" index="2Oq$k0" />
        <child id="1197027833540" name="operation" index="2OqNvi" />
      </concept>
      <concept id="1197029447546" name="jetbrains.mps.baseLanguage.structure.FieldReferenceOperation" flags="nn" index="2OwXpG">
        <reference id="1197029500499" name="fieldDeclaration" index="2Oxat5" />
      </concept>
      <concept id="1145552977093" name="jetbrains.mps.baseLanguage.structure.GenericNewExpression" flags="nn" index="2ShNRf">
        <child id="1145553007750" name="creator" index="2ShVmc" />
      </concept>
      <concept id="1137021947720" name="jetbrains.mps.baseLanguage.structure.ConceptFunction" flags="in" index="2VMwT0">
        <child id="1137022507850" name="body" index="2VODD2" />
      </concept>
      <concept id="1070475926800" name="jetbrains.mps.baseLanguage.structure.StringLiteral" flags="nn" index="Xl_RD">
        <property id="1070475926801" name="value" index="Xl_RC" />
      </concept>
      <concept id="4952749571008284462" name="jetbrains.mps.baseLanguage.structure.CatchVariable" flags="ng" index="XOnhg" />
      <concept id="1081236700937" name="jetbrains.mps.baseLanguage.structure.StaticMethodCall" flags="nn" index="2YIFZM">
        <reference id="1144433194310" name="classConcept" index="1Pybhc" />
      </concept>
      <concept id="1070534058343" name="jetbrains.mps.baseLanguage.structure.NullLiteral" flags="nn" index="10Nm6u" />
      <concept id="1070534370425" name="jetbrains.mps.baseLanguage.structure.IntegerType" flags="in" index="10Oyi0" />
      <concept id="1070534934090" name="jetbrains.mps.baseLanguage.structure.CastExpression" flags="nn" index="10QFUN">
        <child id="1070534934091" name="type" index="10QFUM" />
        <child id="1070534934092" name="expression" index="10QFUP" />
      </concept>
      <concept id="1068431474542" name="jetbrains.mps.baseLanguage.structure.VariableDeclaration" flags="ng" index="33uBYm">
        <property id="1176718929932" name="isFinal" index="3TUv4t" />
        <child id="1068431790190" name="initializer" index="33vP2m" />
      </concept>
      <concept id="1068498886296" name="jetbrains.mps.baseLanguage.structure.VariableReference" flags="nn" index="37vLTw">
        <reference id="1068581517664" name="variableDeclaration" index="3cqZAo" />
      </concept>
      <concept id="1068498886292" name="jetbrains.mps.baseLanguage.structure.ParameterDeclaration" flags="ir" index="37vLTG" />
      <concept id="1068498886294" name="jetbrains.mps.baseLanguage.structure.AssignmentExpression" flags="nn" index="37vLTI" />
      <concept id="1225271177708" name="jetbrains.mps.baseLanguage.structure.StringType" flags="in" index="17QB3L" />
      <concept id="4972933694980447171" name="jetbrains.mps.baseLanguage.structure.BaseVariableDeclaration" flags="ng" index="19Szcq">
        <child id="5680397130376446158" name="type" index="1tU5fm" />
      </concept>
      <concept id="1068580123132" name="jetbrains.mps.baseLanguage.structure.BaseMethodDeclaration" flags="ng" index="3clF44">
        <child id="1068580123133" name="returnType" index="3clF45" />
        <child id="1068580123134" name="parameter" index="3clF46" />
        <child id="1068580123135" name="body" index="3clF47" />
      </concept>
      <concept id="1068580123155" name="jetbrains.mps.baseLanguage.structure.ExpressionStatement" flags="nn" index="3clFbF">
        <child id="1068580123156" name="expression" index="3clFbG" />
      </concept>
      <concept id="1068580123157" name="jetbrains.mps.baseLanguage.structure.Statement" flags="nn" index="3clFbH" />
      <concept id="1068580123159" name="jetbrains.mps.baseLanguage.structure.IfStatement" flags="nn" index="3clFbJ">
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
      <concept id="1204053956946" name="jetbrains.mps.baseLanguage.structure.IMethodCall" flags="ngI" index="1ndlxa">
        <reference id="1068499141037" name="baseMethodDeclaration" index="37wK5l" />
        <child id="1068499141038" name="actualArgument" index="37wK5m" />
        <child id="4972241301747169160" name="typeArgument" index="3PaCim" />
      </concept>
      <concept id="1212685548494" name="jetbrains.mps.baseLanguage.structure.ClassCreator" flags="nn" index="1pGfFk" />
      <concept id="1107535904670" name="jetbrains.mps.baseLanguage.structure.ClassifierType" flags="in" index="3uibUv">
        <reference id="1107535924139" name="classifier" index="3uigEE" />
        <child id="1109201940907" name="parameter" index="11_B2D" />
      </concept>
      <concept id="1081773326031" name="jetbrains.mps.baseLanguage.structure.BinaryOperation" flags="nn" index="3uHJSO">
        <child id="1081773367579" name="rightExpression" index="3uHU7w" />
        <child id="1081773367580" name="leftExpression" index="3uHU7B" />
      </concept>
      <concept id="3093926081414150598" name="jetbrains.mps.baseLanguage.structure.MultipleCatchClause" flags="ng" index="3uVAMA">
        <child id="8276990574895933173" name="catchBody" index="1zc67A" />
        <child id="8276990574895933172" name="throwable" index="1zc67B" />
      </concept>
      <concept id="8276990574909231788" name="jetbrains.mps.baseLanguage.structure.FinallyClause" flags="ng" index="1wplmZ">
        <child id="8276990574909234106" name="finallyBody" index="1wplMD" />
      </concept>
      <concept id="1073239437375" name="jetbrains.mps.baseLanguage.structure.NotEqualsExpression" flags="nn" index="3y3z36" />
      <concept id="5351203823916750322" name="jetbrains.mps.baseLanguage.structure.TryUniversalStatement" flags="nn" index="3J1_TO">
        <child id="8276990574886367510" name="catchClause" index="1zxBo5" />
        <child id="8276990574886367509" name="finallyClause" index="1zxBo6" />
        <child id="8276990574886367508" name="body" index="1zxBo7" />
      </concept>
      <concept id="6329021646629104954" name="jetbrains.mps.baseLanguage.structure.SingleLineComment" flags="nn" index="3SKdUt">
        <child id="8356039341262087992" name="line" index="1aUNEU" />
      </concept>
    </language>
    <language id="443f4c36-fcf5-4eb6-9500-8d06ed259e3e" name="jetbrains.mps.baseLanguage.classifiers">
      <concept id="1205752633985" name="jetbrains.mps.baseLanguage.classifiers.structure.ThisClassifierExpression" flags="nn" index="2WthIp" />
      <concept id="1205756064662" name="jetbrains.mps.baseLanguage.classifiers.structure.IMemberOperation" flags="ngI" index="2WEnae">
        <reference id="1205756909548" name="member" index="2WH_rO" />
      </concept>
      <concept id="1205769003971" name="jetbrains.mps.baseLanguage.classifiers.structure.DefaultClassifierMethodDeclaration" flags="ng" index="2XrIbr" />
      <concept id="1205769149993" name="jetbrains.mps.baseLanguage.classifiers.structure.DefaultClassifierMethodCallOperation" flags="nn" index="2XshWL">
        <child id="1205770614681" name="actualArgument" index="2XxRq1" />
      </concept>
    </language>
    <language id="f61473f9-130f-42f6-b98d-6c438812c2f6" name="jetbrains.mps.baseLanguage.unitTest">
      <concept id="8427750732757990717" name="jetbrains.mps.baseLanguage.unitTest.structure.BinaryAssert" flags="nn" index="3tpDYu">
        <child id="8427750732757990725" name="actual" index="3tpDZA" />
        <child id="8427750732757990724" name="expected" index="3tpDZB" />
      </concept>
      <concept id="1171978097730" name="jetbrains.mps.baseLanguage.unitTest.structure.AssertEquals" flags="nn" index="3vlDli" />
      <concept id="1172017222794" name="jetbrains.mps.baseLanguage.unitTest.structure.Fail" flags="nn" index="3xETmq" />
      <concept id="1172073500303" name="jetbrains.mps.baseLanguage.unitTest.structure.Message" flags="ng" index="3_1$Yv">
        <child id="1172073511101" name="message" index="3_1BAH" />
      </concept>
      <concept id="1172075514136" name="jetbrains.mps.baseLanguage.unitTest.structure.MessageHolder" flags="ngI" index="3_9gw8">
        <child id="1172075534298" name="message" index="3_9lra" />
      </concept>
    </language>
    <language id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core">
      <concept id="1133920641626" name="jetbrains.mps.lang.core.structure.BaseConcept" flags="ng" index="2VYdi">
        <child id="5169995583184591170" name="smodelAttribute" index="lGtFl" />
      </concept>
      <concept id="1169194658468" name="jetbrains.mps.lang.core.structure.INamedConcept" flags="ngI" index="TrEIO">
        <property id="1169194664001" name="name" index="TrG5h" />
      </concept>
      <concept id="709746936026466394" name="jetbrains.mps.lang.core.structure.ChildAttribute" flags="ng" index="3VBwX9">
        <property id="709746936026609031" name="linkId" index="3V$3ak" />
        <property id="709746936026609029" name="role_DebugInfo" index="3V$3am" />
      </concept>
      <concept id="4452961908202556907" name="jetbrains.mps.lang.core.structure.BaseCommentAttribute" flags="ng" index="1X3_iC">
        <child id="3078666699043039389" name="commentedNode" index="8Wnug" />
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
    <language id="817e4e70-961e-4a95-98a1-15e9f32231f1" name="jetbrains.mps.ide.httpsupport">
      <concept id="6040064942661848791" name="jetbrains.mps.ide.httpsupport.structure.QueryPath" flags="ng" index="std77">
        <child id="6040064942661848818" name="segmetns" index="std7y" />
      </concept>
      <concept id="6040064942661848792" name="jetbrains.mps.ide.httpsupport.structure.QuerySegment" flags="ng" index="std78">
        <property id="6040064942662280271" name="segment" index="svBHv" />
      </concept>
      <concept id="5111696079053507374" name="jetbrains.mps.ide.httpsupport.structure.DefaultParameterConverter" flags="ng" index="1TjqYI">
        <child id="5111696079053507400" name="parameterType" index="1TjqZ8" />
      </concept>
      <concept id="8009469105144333872" name="jetbrains.mps.ide.httpsupport.structure.IDEAPlatformPortProvider" flags="ng" index="1WJPY7" />
      <concept id="4622937352052264727" name="jetbrains.mps.ide.httpsupport.structure.ParameterInitializer" flags="ng" index="1ZOzog">
        <reference id="4622937352052264728" name="parameter" index="1ZOzov" />
        <child id="4622937352052264730" name="value" index="1ZOzot" />
      </concept>
      <concept id="4622937352052264595" name="jetbrains.mps.ide.httpsupport.structure.RequestURLBuilderExpression" flags="ng" index="1ZOzuk">
        <reference id="4622937352052264638" name="requestHandler" index="1ZOzuT" />
        <child id="8009469105144444496" name="port" index="1WJIZB" />
        <child id="4622937352052298487" name="initializer" index="1ZOqJK" />
      </concept>
    </language>
  </registry>
  <node concept="1lH9Xt" id="toFl8p6ebE">
    <property role="TrG5h" value="TestDefaultParameterConverter" />
    <property role="3DII0k" value="2hh8MJdVwqX/command" />
    <node concept="1qefOq" id="toFl8p6pda" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6qZA" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6tAb" role="1TjqZ8">
          <ref role="3uigEE" to="wyt6:~Integer" resolve="Integer" />
        </node>
        <node concept="7CXmI" id="toFl8p6r2I" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6r3M" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6rCR" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6rCT" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6tBc" role="1TjqZ8">
          <ref role="3uigEE" to="wyt6:~Long" resolve="Long" />
        </node>
        <node concept="7CXmI" id="toFl8p6rCV" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6rCW" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6rTQ" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6rTS" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6tCd" role="1TjqZ8">
          <ref role="3uigEE" to="wyt6:~Float" resolve="Float" />
        </node>
        <node concept="7CXmI" id="toFl8p6rTU" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6rTV" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6rVg" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6rVi" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6tDe" role="1TjqZ8">
          <ref role="3uigEE" to="wyt6:~Double" resolve="Double" />
        </node>
        <node concept="7CXmI" id="toFl8p6rVk" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6rVl" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6rVI" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6rVK" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6tEf" role="1TjqZ8">
          <ref role="3uigEE" to="wyt6:~Boolean" resolve="Boolean" />
        </node>
        <node concept="7CXmI" id="toFl8p6rVM" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6rVN" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6rYg" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6rYi" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6tFg" role="1TjqZ8">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
        <node concept="7CXmI" id="toFl8p6rYk" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6rYl" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6tVL" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6tVN" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6tVO" role="1TjqZ8">
          <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
        </node>
        <node concept="7CXmI" id="toFl8p6tVP" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6tVQ" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6tVR" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6tVT" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6tVU" role="1TjqZ8">
          <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
        </node>
        <node concept="7CXmI" id="toFl8p6tVV" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6tVW" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6tVX" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6tVZ" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6tW0" role="1TjqZ8">
          <ref role="3uigEE" to="lui2:~SModuleReference" resolve="SModuleReference" />
        </node>
        <node concept="7CXmI" id="toFl8p6tW1" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6tW2" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6rZW" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6rZY" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6u3W" role="1TjqZ8">
          <ref role="3uigEE" to="mhbf:~SNodeId" resolve="SNodeId" />
        </node>
        <node concept="7CXmI" id="toFl8p6s00" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6s01" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6s0G" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6s0I" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6tQ4" role="1TjqZ8">
          <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
        </node>
        <node concept="7CXmI" id="toFl8p6s0K" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6s0L" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6s1y" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6s1$" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6tR8" role="1TjqZ8">
          <ref role="3uigEE" to="lui2:~SModuleReference" resolve="SModuleReference" />
        </node>
        <node concept="7CXmI" id="toFl8p6s1A" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6s1B" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6u7n" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6u7p" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6u7q" role="1TjqZ8">
          <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
        </node>
        <node concept="7CXmI" id="toFl8p6u7r" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6u7s" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6u7t" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6u7v" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6u7w" role="1TjqZ8">
          <ref role="3uigEE" to="lui2:~SModuleReference" resolve="SModuleReference" />
        </node>
        <node concept="7CXmI" id="toFl8p6u7x" role="lGtFl">
          <node concept="7OXhh" id="toFl8p6u7y" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p6u7i" role="1SKRRt">
      <node concept="1TjqYI" id="toFl8p6u7k" role="1qenE9">
        <node concept="3uibUv" id="toFl8p6uc2" role="1TjqZ8">
          <ref role="3uigEE" to="wyt6:~Object" resolve="Object" />
        </node>
        <node concept="7CXmI" id="77$odk0zBNw" role="lGtFl">
          <node concept="2DdRWr" id="77$odk0zBNx" role="7EUXB" />
        </node>
      </node>
    </node>
  </node>
  <node concept="1lH9Xt" id="toFl8p77wT">
    <property role="TrG5h" value="TestQueryPath" />
    <property role="3DII0k" value="2hh8MJdVwqX/command" />
    <node concept="1qefOq" id="toFl8p77wU" role="1SKRRt">
      <node concept="std77" id="toFl8p77wW" role="1qenE9">
        <node concept="std78" id="toFl8p77wY" role="std7y">
          <property role="svBHv" value="test1" />
        </node>
        <node concept="std78" id="toFl8p77x1" role="std7y">
          <property role="svBHv" value="test2" />
        </node>
        <node concept="7CXmI" id="toFl8p77x4" role="lGtFl">
          <node concept="7OXhh" id="toFl8p77x6" role="7EUXB" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p77xm" role="1SKRRt">
      <node concept="std78" id="toFl8p77zK" role="1qenE9">
        <node concept="7CXmI" id="toFl8p77zM" role="lGtFl">
          <node concept="29bkU" id="toFl8p77zN" role="7EUXB">
            <node concept="2PQEqo" id="toFl8p77zR" role="3lydCh">
              <ref role="39XzEq" to="vbym:5fiBL1fFr3t" />
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p77xX" role="1SKRRt">
      <node concept="std78" id="toFl8p77ze" role="1qenE9">
        <property role="svBHv" value="abcdefghijklmnoprqstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ" />
        <node concept="7CXmI" id="toFl8p77zG" role="lGtFl">
          <node concept="7OXhh" id="toFl8p77zI" role="7EUXB" />
        </node>
        <node concept="3xLA65" id="toFl8p77$q" role="lGtFl">
          <property role="TrG5h" value="RFC3986-unreserved" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p77zT" role="1SKRRt">
      <node concept="std78" id="toFl8p77$$" role="1qenE9">
        <property role="svBHv" value="!$&amp;'()*+,;=" />
        <node concept="7CXmI" id="toFl8p77MK" role="lGtFl">
          <node concept="7OXhh" id="toFl8p77MM" role="7EUXB" />
        </node>
        <node concept="3xLA65" id="toFl8p77MO" role="lGtFl">
          <property role="TrG5h" value="RFC3986-sub-delims" />
        </node>
      </node>
    </node>
    <node concept="1qefOq" id="toFl8p77MS" role="1SKRRt">
      <node concept="std78" id="toFl8p77Nf" role="1qenE9">
        <property role="svBHv" value=":@%AA" />
        <node concept="7CXmI" id="toFl8p77Nh" role="lGtFl">
          <node concept="7OXhh" id="toFl8p77Nj" role="7EUXB" />
        </node>
        <node concept="3xLA65" id="toFl8p77Nl" role="lGtFl">
          <property role="TrG5h" value="RFC3986-other" />
        </node>
      </node>
    </node>
  </node>
  <node concept="1lH9Xt" id="toFl8p7__m">
    <property role="TrG5h" value="TestRHBehavior" />
    <property role="3DII0k" value="2hh8MJdVwqX/command" />
    <node concept="2XrIbr" id="toFl8p7_Cw" role="1qtyYc">
      <property role="TrG5h" value="testRequestResponse" />
      <node concept="3cqZAl" id="toFl8p7_CI" role="3clF45" />
      <node concept="3clFbS" id="toFl8p7_Cy" role="3clF47">
        <node concept="3clFbF" id="30pFmTippj9" role="3cqZAp">
          <node concept="2OqwBi" id="30pFmTippj3" role="3clFbG">
            <node concept="2WthIp" id="30pFmTippj6" role="2Oq$k0" />
            <node concept="2XshWL" id="30pFmTippj8" role="2OqNvi">
              <ref role="2WH_rO" node="30pFmTipmw_" resolve="testRequestResponse" />
              <node concept="37vLTw" id="30pFmTippoC" role="2XxRq1">
                <ref role="3cqZAo" node="toFl8p7DEW" resolve="requestUrl" />
              </node>
              <node concept="Xl_RD" id="30pFmTippqJ" role="2XxRq1">
                <property role="Xl_RC" value="GET" />
              </node>
              <node concept="37vLTw" id="30pFmTipptq" role="2XxRq1">
                <ref role="3cqZAo" node="toFl8p7DQ7" resolve="exectedRetCode" />
              </node>
              <node concept="37vLTw" id="30pFmTippvS" role="2XxRq1">
                <ref role="3cqZAo" node="49_GDO7_KIy" resolve="expectedResponse" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="toFl8p7DEW" role="3clF46">
        <property role="TrG5h" value="requestUrl" />
        <node concept="17QB3L" id="toFl8p7DEV" role="1tU5fm" />
      </node>
      <node concept="37vLTG" id="toFl8p7DQ7" role="3clF46">
        <property role="TrG5h" value="exectedRetCode" />
        <node concept="10Oyi0" id="49_GDO7AouH" role="1tU5fm" />
      </node>
      <node concept="37vLTG" id="49_GDO7_KIy" role="3clF46">
        <property role="TrG5h" value="expectedResponse" />
        <node concept="17QB3L" id="49_GDO7_KS8" role="1tU5fm" />
      </node>
    </node>
    <node concept="2XrIbr" id="30pFmTipmw_" role="1qtyYc">
      <property role="TrG5h" value="testRequestResponse" />
      <node concept="3cqZAl" id="30pFmTipmwA" role="3clF45" />
      <node concept="3clFbS" id="30pFmTipmwB" role="3clF47">
        <node concept="3J1_TO" id="30pFmTipmwC" role="3cqZAp">
          <node concept="3clFbS" id="30pFmTipmwD" role="1zxBo7">
            <node concept="3cpWs8" id="30pFmTipmwE" role="3cqZAp">
              <node concept="3cpWsn" id="30pFmTipmwF" role="3cpWs9">
                <property role="3TUv4t" value="false" />
                <property role="TrG5h" value="obj" />
                <node concept="3uibUv" id="30pFmTipmwG" role="1tU5fm">
                  <ref role="3uigEE" to="zf81:~URL" resolve="URL" />
                </node>
                <node concept="2ShNRf" id="30pFmTipmwH" role="33vP2m">
                  <node concept="1pGfFk" id="30pFmTipmwI" role="2ShVmc">
                    <ref role="37wK5l" to="zf81:~URL.&lt;init&gt;(java.lang.String)" resolve="URL" />
                    <node concept="37vLTw" id="30pFmTipmwJ" role="37wK5m">
                      <ref role="3cqZAo" node="30pFmTipmy2" resolve="requestUrl" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="30pFmTipmwK" role="3cqZAp">
              <node concept="3cpWsn" id="30pFmTipmwL" role="3cpWs9">
                <property role="3TUv4t" value="false" />
                <property role="TrG5h" value="con" />
                <node concept="3uibUv" id="30pFmTipmwM" role="1tU5fm">
                  <ref role="3uigEE" to="zf81:~HttpURLConnection" resolve="HttpURLConnection" />
                </node>
                <node concept="0kSF2" id="30pFmTipmwN" role="33vP2m">
                  <node concept="3uibUv" id="30pFmTipmwO" role="0kSFW">
                    <ref role="3uigEE" to="zf81:~HttpURLConnection" resolve="HttpURLConnection" />
                  </node>
                  <node concept="2OqwBi" id="30pFmTipmwP" role="0kSFX">
                    <node concept="37vLTw" id="30pFmTipmwQ" role="2Oq$k0">
                      <ref role="3cqZAo" node="30pFmTipmwF" resolve="obj" />
                    </node>
                    <node concept="liA8E" id="30pFmTipmwR" role="2OqNvi">
                      <ref role="37wK5l" to="zf81:~URL.openConnection()" resolve="openConnection" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="30pFmTipnGb" role="3cqZAp">
              <node concept="2OqwBi" id="30pFmTipnPx" role="3clFbG">
                <node concept="37vLTw" id="30pFmTipnG9" role="2Oq$k0">
                  <ref role="3cqZAo" node="30pFmTipmwL" resolve="con" />
                </node>
                <node concept="liA8E" id="30pFmTipoU_" role="2OqNvi">
                  <ref role="37wK5l" to="zf81:~HttpURLConnection.setRequestMethod(java.lang.String)" resolve="setRequestMethod" />
                  <node concept="37vLTw" id="30pFmTipoZ8" role="37wK5m">
                    <ref role="3cqZAo" node="30pFmTipnaD" resolve="method" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3SKdUt" id="6FGmTJrToVF" role="3cqZAp">
              <node concept="1PaTwC" id="6FGmTJrToVG" role="1aUNEU">
                <node concept="3oM_SD" id="6FGmTJrToVH" role="1PaTwD">
                  <property role="3oM_SC" value="workaround" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTphu" role="1PaTwD">
                  <property role="3oM_SC" value="for" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTpkD" role="1PaTwD">
                  <property role="3oM_SC" value="MPS-40412" />
                </node>
              </node>
            </node>
            <node concept="3SKdUt" id="6FGmTJrTmlG" role="3cqZAp">
              <node concept="1PaTwC" id="6FGmTJrTmlH" role="1aUNEU">
                <node concept="3oM_SD" id="6FGmTJrTmYv" role="1PaTwD">
                  <property role="3oM_SC" value="supplies" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYw" role="1PaTwD">
                  <property role="3oM_SC" value="the" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYx" role="1PaTwD">
                  <property role="3oM_SC" value="authentication-token" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYy" role="1PaTwD">
                  <property role="3oM_SC" value="header," />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYz" role="1PaTwD">
                  <property role="3oM_SC" value="removing" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmY$" role="1PaTwD">
                  <property role="3oM_SC" value="the" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmY_" role="1PaTwD">
                  <property role="3oM_SC" value="need" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYA" role="1PaTwD">
                  <property role="3oM_SC" value="for" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYB" role="1PaTwD">
                  <property role="3oM_SC" value="allowUnsignedRequests." />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYC" role="1PaTwD">
                  <property role="3oM_SC" value="" />
                </node>
              </node>
            </node>
            <node concept="3SKdUt" id="6FGmTJrTn4R" role="3cqZAp">
              <node concept="1PaTwC" id="6FGmTJrTn4r" role="1aUNEU">
                <node concept="3oM_SD" id="6FGmTJrTmYN" role="1PaTwD">
                  <property role="3oM_SC" value="changes" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYO" role="1PaTwD">
                  <property role="3oM_SC" value="the" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYP" role="1PaTwD">
                  <property role="3oM_SC" value="requests" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYQ" role="1PaTwD">
                  <property role="3oM_SC" value="to" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYR" role="1PaTwD">
                  <property role="3oM_SC" value="authenticated" />
                </node>
                <node concept="3oM_SD" id="6FGmTJrTmYS" role="1PaTwD">
                  <property role="3oM_SC" value="ones" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="6FGmTJrThc1" role="3cqZAp">
              <node concept="2OqwBi" id="6FGmTJrTkd2" role="3clFbG">
                <node concept="2YIFZM" id="6FGmTJrTjkR" role="2Oq$k0">
                  <ref role="1Pybhc" to="e5vs:~BuiltInServerManager" resolve="BuiltInServerManager" />
                  <ref role="37wK5l" to="e5vs:~BuiltInServerManager.getInstance()" resolve="getInstance" />
                </node>
                <node concept="liA8E" id="6FGmTJrTkd3" role="2OqNvi">
                  <ref role="37wK5l" to="e5vs:~BuiltInServerManager.configureRequestToWebServer(java.net.URLConnection)" resolve="configureRequestToWebServer" />
                  <node concept="37vLTw" id="6FGmTJrTkd4" role="37wK5m">
                    <ref role="3cqZAo" node="30pFmTipmwL" resolve="con" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="30pFmTipmwS" role="3cqZAp">
              <node concept="2OqwBi" id="30pFmTipmwT" role="3clFbG">
                <node concept="37vLTw" id="30pFmTipmwU" role="2Oq$k0">
                  <ref role="3cqZAo" node="30pFmTipmwL" resolve="con" />
                </node>
                <node concept="liA8E" id="30pFmTipmwV" role="2OqNvi">
                  <ref role="37wK5l" to="zf81:~URLConnection.connect()" resolve="connect" />
                </node>
              </node>
            </node>
            <node concept="3clFbH" id="30pFmTipmwW" role="3cqZAp" />
            <node concept="3vlDli" id="30pFmTipmwX" role="3cqZAp">
              <node concept="2OqwBi" id="30pFmTipmwY" role="3tpDZA">
                <node concept="37vLTw" id="30pFmTipmwZ" role="2Oq$k0">
                  <ref role="3cqZAo" node="30pFmTipmwL" resolve="con" />
                </node>
                <node concept="liA8E" id="30pFmTipmx0" role="2OqNvi">
                  <ref role="37wK5l" to="zf81:~HttpURLConnection.getResponseCode()" resolve="getResponseCode" />
                </node>
              </node>
              <node concept="37vLTw" id="30pFmTipmx1" role="3tpDZB">
                <ref role="3cqZAo" node="30pFmTipmy4" resolve="exectedRetCode" />
              </node>
            </node>
            <node concept="3clFbJ" id="30pFmTipmx2" role="3cqZAp">
              <node concept="3clFbS" id="30pFmTipmx3" role="3clFbx">
                <node concept="3cpWs8" id="30pFmTipmx4" role="3cqZAp">
                  <node concept="3cpWsn" id="30pFmTipmx5" role="3cpWs9">
                    <property role="3TUv4t" value="false" />
                    <property role="TrG5h" value="in" />
                    <node concept="3uibUv" id="30pFmTipmx6" role="1tU5fm">
                      <ref role="3uigEE" to="guwi:~BufferedReader" resolve="BufferedReader" />
                    </node>
                    <node concept="2ShNRf" id="30pFmTipmx7" role="33vP2m">
                      <node concept="1pGfFk" id="30pFmTipmx8" role="2ShVmc">
                        <ref role="37wK5l" to="guwi:~BufferedReader.&lt;init&gt;(java.io.Reader)" resolve="BufferedReader" />
                        <node concept="2ShNRf" id="30pFmTipmx9" role="37wK5m">
                          <node concept="1pGfFk" id="30pFmTipmxa" role="2ShVmc">
                            <ref role="37wK5l" to="guwi:~InputStreamReader.&lt;init&gt;(java.io.InputStream)" resolve="InputStreamReader" />
                            <node concept="2OqwBi" id="30pFmTipmxb" role="37wK5m">
                              <node concept="37vLTw" id="30pFmTipmxc" role="2Oq$k0">
                                <ref role="3cqZAo" node="30pFmTipmwL" resolve="con" />
                              </node>
                              <node concept="liA8E" id="30pFmTipmxd" role="2OqNvi">
                                <ref role="37wK5l" to="zf81:~URLConnection.getInputStream()" resolve="getInputStream" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="3cpWs8" id="30pFmTipmxe" role="3cqZAp">
                  <node concept="3cpWsn" id="30pFmTipmxf" role="3cpWs9">
                    <property role="3TUv4t" value="false" />
                    <property role="TrG5h" value="inputLine" />
                    <node concept="3uibUv" id="30pFmTipmxg" role="1tU5fm">
                      <ref role="3uigEE" to="wyt6:~String" resolve="String" />
                    </node>
                  </node>
                </node>
                <node concept="3cpWs8" id="30pFmTipmxh" role="3cqZAp">
                  <node concept="3cpWsn" id="30pFmTipmxi" role="3cpWs9">
                    <property role="3TUv4t" value="false" />
                    <property role="TrG5h" value="response" />
                    <node concept="3uibUv" id="30pFmTipmxj" role="1tU5fm">
                      <ref role="3uigEE" to="wyt6:~StringBuffer" resolve="StringBuffer" />
                    </node>
                    <node concept="2ShNRf" id="30pFmTipmxk" role="33vP2m">
                      <node concept="1pGfFk" id="30pFmTipmxl" role="2ShVmc">
                        <ref role="37wK5l" to="wyt6:~StringBuffer.&lt;init&gt;()" resolve="StringBuffer" />
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="2$JKZl" id="30pFmTipmxm" role="3cqZAp">
                  <node concept="3y3z36" id="30pFmTipmxn" role="2$JKZa">
                    <node concept="1eOMI4" id="30pFmTipmxo" role="3uHU7B">
                      <node concept="37vLTI" id="30pFmTipmxp" role="1eOMHV">
                        <node concept="37vLTw" id="30pFmTipmxq" role="37vLTJ">
                          <ref role="3cqZAo" node="30pFmTipmxf" resolve="inputLine" />
                        </node>
                        <node concept="2OqwBi" id="30pFmTipmxr" role="37vLTx">
                          <node concept="37vLTw" id="30pFmTipmxs" role="2Oq$k0">
                            <ref role="3cqZAo" node="30pFmTipmx5" resolve="in" />
                          </node>
                          <node concept="liA8E" id="30pFmTipmxt" role="2OqNvi">
                            <ref role="37wK5l" to="guwi:~BufferedReader.readLine()" resolve="readLine" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="10Nm6u" id="30pFmTipmxu" role="3uHU7w" />
                  </node>
                  <node concept="3clFbS" id="30pFmTipmxv" role="2LFqv$">
                    <node concept="3clFbF" id="30pFmTipmxw" role="3cqZAp">
                      <node concept="2OqwBi" id="30pFmTipmxx" role="3clFbG">
                        <node concept="37vLTw" id="30pFmTipmxy" role="2Oq$k0">
                          <ref role="3cqZAo" node="30pFmTipmxi" resolve="response" />
                        </node>
                        <node concept="liA8E" id="30pFmTipmxz" role="2OqNvi">
                          <ref role="37wK5l" to="wyt6:~StringBuffer.append(java.lang.String)" resolve="append" />
                          <node concept="37vLTw" id="30pFmTipmx$" role="37wK5m">
                            <ref role="3cqZAo" node="30pFmTipmxf" resolve="inputLine" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="3clFbF" id="30pFmTipmx_" role="3cqZAp">
                  <node concept="2OqwBi" id="30pFmTipmxA" role="3clFbG">
                    <node concept="37vLTw" id="30pFmTipmxB" role="2Oq$k0">
                      <ref role="3cqZAo" node="30pFmTipmx5" resolve="in" />
                    </node>
                    <node concept="liA8E" id="30pFmTipmxC" role="2OqNvi">
                      <ref role="37wK5l" to="guwi:~BufferedReader.close()" resolve="close" />
                    </node>
                  </node>
                </node>
                <node concept="3clFbH" id="30pFmTipmxD" role="3cqZAp" />
                <node concept="3vlDli" id="30pFmTipmxE" role="3cqZAp">
                  <node concept="37vLTw" id="30pFmTipmxF" role="3tpDZB">
                    <ref role="3cqZAo" node="30pFmTipmy6" resolve="expectedResponse" />
                  </node>
                  <node concept="2OqwBi" id="30pFmTipmxG" role="3tpDZA">
                    <node concept="37vLTw" id="30pFmTipmxH" role="2Oq$k0">
                      <ref role="3cqZAo" node="30pFmTipmxi" resolve="response" />
                    </node>
                    <node concept="liA8E" id="30pFmTipmxI" role="2OqNvi">
                      <ref role="37wK5l" to="wyt6:~StringBuffer.toString()" resolve="toString" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3y3z36" id="30pFmTipmxJ" role="3clFbw">
                <node concept="10Nm6u" id="30pFmTipmxK" role="3uHU7w" />
                <node concept="37vLTw" id="30pFmTipmxL" role="3uHU7B">
                  <ref role="3cqZAo" node="30pFmTipmy6" resolve="expectedResponse" />
                </node>
              </node>
            </node>
            <node concept="3clFbH" id="30pFmTipmxM" role="3cqZAp" />
          </node>
          <node concept="3uVAMA" id="30pFmTipmxN" role="1zxBo5">
            <node concept="XOnhg" id="30pFmTipmxO" role="1zc67B">
              <property role="3TUv4t" value="false" />
              <property role="TrG5h" value="exception" />
              <node concept="nSUau" id="30pFmTipmxP" role="1tU5fm">
                <node concept="3uibUv" id="30pFmTipmxQ" role="nSUat">
                  <ref role="3uigEE" to="guwi:~IOException" resolve="IOException" />
                </node>
              </node>
            </node>
            <node concept="3clFbS" id="30pFmTipmxR" role="1zc67A">
              <node concept="3xETmq" id="30pFmTipmxS" role="3cqZAp">
                <node concept="3_1$Yv" id="30pFmTipmxT" role="3_9lra">
                  <node concept="3cpWs3" id="30pFmTipmxU" role="3_1BAH">
                    <node concept="2YIFZM" id="30pFmTipmxV" role="3uHU7w">
                      <ref role="37wK5l" to="9w4s:~ExceptionUtil.getThrowableText(java.lang.Throwable)" resolve="getThrowableText" />
                      <ref role="1Pybhc" to="9w4s:~ExceptionUtil" resolve="ExceptionUtil" />
                      <node concept="37vLTw" id="30pFmTipmxW" role="37wK5m">
                        <ref role="3cqZAo" node="30pFmTipmxO" resolve="exception" />
                      </node>
                    </node>
                    <node concept="3cpWs3" id="30pFmTipmxX" role="3uHU7B">
                      <node concept="3cpWs3" id="30pFmTipmxY" role="3uHU7B">
                        <node concept="Xl_RD" id="30pFmTipmxZ" role="3uHU7B">
                          <property role="Xl_RC" value="got exception on testing" />
                        </node>
                        <node concept="37vLTw" id="30pFmTipmy0" role="3uHU7w">
                          <ref role="3cqZAo" node="30pFmTipmy2" resolve="requestUrl" />
                        </node>
                      </node>
                      <node concept="Xl_RD" id="30pFmTipmy1" role="3uHU7w">
                        <property role="Xl_RC" value=":\n" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="30pFmTipmy2" role="3clF46">
        <property role="TrG5h" value="requestUrl" />
        <node concept="17QB3L" id="30pFmTipmy3" role="1tU5fm" />
      </node>
      <node concept="37vLTG" id="30pFmTipnaD" role="3clF46">
        <property role="TrG5h" value="method" />
        <node concept="17QB3L" id="30pFmTipnho" role="1tU5fm" />
      </node>
      <node concept="37vLTG" id="30pFmTipmy4" role="3clF46">
        <property role="TrG5h" value="exectedRetCode" />
        <node concept="10Oyi0" id="30pFmTipmy5" role="1tU5fm" />
      </node>
      <node concept="37vLTG" id="30pFmTipmy6" role="3clF46">
        <property role="TrG5h" value="expectedResponse" />
        <node concept="17QB3L" id="30pFmTipmy7" role="1tU5fm" />
      </node>
    </node>
    <node concept="2XrIbr" id="49_GDO7Af6L" role="1qtyYc">
      <property role="TrG5h" value="buildRequest" />
      <node concept="17QB3L" id="49_GDO7Afb$" role="3clF45" />
      <node concept="3clFbS" id="49_GDO7Af6N" role="3clF47">
        <node concept="3cpWs6" id="49_GDO7AfqR" role="3cqZAp">
          <node concept="3cpWs3" id="49_GDO7Aj_6" role="3cqZAk">
            <node concept="3cpWs3" id="49_GDO7Ag6l" role="3uHU7B">
              <node concept="Xl_RD" id="49_GDO7AfCD" role="3uHU7B">
                <property role="Xl_RC" value="http://localhost:" />
              </node>
              <node concept="2OqwBi" id="6WBmrsj_TTb" role="3uHU7w">
                <node concept="2YIFZM" id="6WBmrsj_TBF" role="2Oq$k0">
                  <ref role="37wK5l" to="e5vs:~BuiltInServerManager.getInstance()" resolve="getInstance" />
                  <ref role="1Pybhc" to="e5vs:~BuiltInServerManager" resolve="BuiltInServerManager" />
                </node>
                <node concept="liA8E" id="6WBmrsj_UYg" role="2OqNvi">
                  <ref role="37wK5l" to="e5vs:~BuiltInServerManager.getPort()" resolve="getPort" />
                </node>
              </node>
            </node>
            <node concept="37vLTw" id="49_GDO7Ak0O" role="3uHU7w">
              <ref role="3cqZAo" node="49_GDO7Afcr" resolve="path" />
            </node>
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="49_GDO7Afcr" role="3clF46">
        <property role="TrG5h" value="path" />
        <node concept="17QB3L" id="49_GDO7Afcq" role="1tU5fm" />
      </node>
    </node>
    <node concept="1LZb2c" id="toFl8p7_Bf" role="1SL9yI">
      <property role="TrG5h" value="testRHSimple" />
      <node concept="3cqZAl" id="toFl8p7_Bg" role="3clF45" />
      <node concept="3clFbS" id="toFl8p7_Bk" role="3clF47">
        <node concept="3cpWs8" id="49_GDO7AlqM" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7AlqP" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="49_GDO7AlqK" role="1tU5fm" />
            <node concept="2OqwBi" id="49_GDO7AlT6" role="33vP2m">
              <node concept="2WthIp" id="49_GDO7AlEn" role="2Oq$k0" />
              <node concept="2XshWL" id="49_GDO7AlTI" role="2OqNvi">
                <ref role="2WH_rO" node="49_GDO7Af6L" resolve="buildRequest" />
                <node concept="Xl_RD" id="49_GDO7AlV5" role="2XxRq1">
                  <property role="Xl_RC" value="/handlerTest/simple" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="49_GDO7Akxy" role="3cqZAp">
          <node concept="2OqwBi" id="49_GDO7Akxs" role="3clFbG">
            <node concept="2WthIp" id="49_GDO7Akxv" role="2Oq$k0" />
            <node concept="2XshWL" id="49_GDO7Akxx" role="2OqNvi">
              <ref role="2WH_rO" node="toFl8p7_Cw" resolve="testRequestResponse" />
              <node concept="37vLTw" id="49_GDO7Anqs" role="2XxRq1">
                <ref role="3cqZAo" node="49_GDO7AlqP" resolve="url" />
              </node>
              <node concept="3cmrfG" id="49_GDO7AnD_" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="Xl_RD" id="49_GDO7AoKD" role="2XxRq1">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="30pFmTiplQW" role="1SL9yI">
      <property role="TrG5h" value="testRHPost" />
      <node concept="3cqZAl" id="30pFmTiplQX" role="3clF45" />
      <node concept="3clFbS" id="30pFmTiplQY" role="3clF47">
        <node concept="3cpWs8" id="30pFmTiplQZ" role="3cqZAp">
          <node concept="3cpWsn" id="30pFmTiplR0" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="30pFmTiplR1" role="1tU5fm" />
            <node concept="2OqwBi" id="30pFmTiplR2" role="33vP2m">
              <node concept="2WthIp" id="30pFmTiplR3" role="2Oq$k0" />
              <node concept="2XshWL" id="30pFmTiplR4" role="2OqNvi">
                <ref role="2WH_rO" node="49_GDO7Af6L" resolve="buildRequest" />
                <node concept="Xl_RD" id="30pFmTiplR5" role="2XxRq1">
                  <property role="Xl_RC" value="/handlerTest/simplePost" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="30pFmTiplR6" role="3cqZAp">
          <node concept="2OqwBi" id="30pFmTiplR7" role="3clFbG">
            <node concept="2WthIp" id="30pFmTiplR8" role="2Oq$k0" />
            <node concept="2XshWL" id="30pFmTiplR9" role="2OqNvi">
              <ref role="2WH_rO" node="30pFmTipmw_" resolve="testRequestResponse" />
              <node concept="37vLTw" id="30pFmTiplRa" role="2XxRq1">
                <ref role="3cqZAo" node="30pFmTiplR0" resolve="url" />
              </node>
              <node concept="Xl_RD" id="30pFmTipq5E" role="2XxRq1">
                <property role="Xl_RC" value="POST" />
              </node>
              <node concept="3cmrfG" id="30pFmTiplRb" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="Xl_RD" id="30pFmTiplRc" role="2XxRq1">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="30pFmTipqy_" role="1SL9yI">
      <property role="TrG5h" value="testRHPostWithGet" />
      <node concept="3cqZAl" id="30pFmTipqyA" role="3clF45" />
      <node concept="3clFbS" id="30pFmTipqyB" role="3clF47">
        <node concept="3cpWs8" id="30pFmTipqyC" role="3cqZAp">
          <node concept="3cpWsn" id="30pFmTipqyD" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="30pFmTipqyE" role="1tU5fm" />
            <node concept="2OqwBi" id="30pFmTipqyF" role="33vP2m">
              <node concept="2WthIp" id="30pFmTipqyG" role="2Oq$k0" />
              <node concept="2XshWL" id="30pFmTipqyH" role="2OqNvi">
                <ref role="2WH_rO" node="49_GDO7Af6L" resolve="buildRequest" />
                <node concept="Xl_RD" id="30pFmTipqyI" role="2XxRq1">
                  <property role="Xl_RC" value="/handlerTest/simplePost" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="30pFmTipqyJ" role="3cqZAp">
          <node concept="2OqwBi" id="30pFmTipqyK" role="3clFbG">
            <node concept="2WthIp" id="30pFmTipqyL" role="2Oq$k0" />
            <node concept="2XshWL" id="30pFmTipqyM" role="2OqNvi">
              <ref role="2WH_rO" node="30pFmTipmw_" resolve="testRequestResponse" />
              <node concept="37vLTw" id="30pFmTipqyN" role="2XxRq1">
                <ref role="3cqZAo" node="30pFmTipqyD" resolve="url" />
              </node>
              <node concept="Xl_RD" id="30pFmTipqyO" role="2XxRq1">
                <property role="Xl_RC" value="GET" />
              </node>
              <node concept="3cmrfG" id="30pFmTipqyP" role="2XxRq1">
                <property role="3cmrfH" value="404" />
              </node>
              <node concept="10Nm6u" id="30pFmTipqW$" role="2XxRq1" />
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="30pFmTipr3k" role="1SL9yI">
      <property role="TrG5h" value="testRHPostOrGet" />
      <node concept="3cqZAl" id="30pFmTipr3l" role="3clF45" />
      <node concept="3clFbS" id="30pFmTipr3m" role="3clF47">
        <node concept="3cpWs8" id="30pFmTipr3n" role="3cqZAp">
          <node concept="3cpWsn" id="30pFmTipr3o" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="30pFmTipr3p" role="1tU5fm" />
            <node concept="2OqwBi" id="30pFmTipr3q" role="33vP2m">
              <node concept="2WthIp" id="30pFmTipr3r" role="2Oq$k0" />
              <node concept="2XshWL" id="30pFmTipr3s" role="2OqNvi">
                <ref role="2WH_rO" node="49_GDO7Af6L" resolve="buildRequest" />
                <node concept="Xl_RD" id="30pFmTipr3t" role="2XxRq1">
                  <property role="Xl_RC" value="/handlerTest/simplePostGet" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="30pFmTiprL2" role="3cqZAp">
          <node concept="2OqwBi" id="30pFmTiprL3" role="3clFbG">
            <node concept="2WthIp" id="30pFmTiprL4" role="2Oq$k0" />
            <node concept="2XshWL" id="30pFmTiprL5" role="2OqNvi">
              <ref role="2WH_rO" node="30pFmTipmw_" resolve="testRequestResponse" />
              <node concept="37vLTw" id="30pFmTiprL6" role="2XxRq1">
                <ref role="3cqZAo" node="30pFmTipr3o" resolve="url" />
              </node>
              <node concept="Xl_RD" id="30pFmTiprL7" role="2XxRq1">
                <property role="Xl_RC" value="POST" />
              </node>
              <node concept="3cmrfG" id="30pFmTiprL8" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="Xl_RD" id="30pFmTiprL9" role="2XxRq1">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="30pFmTiprSc" role="3cqZAp">
          <node concept="2OqwBi" id="30pFmTiprSd" role="3clFbG">
            <node concept="2WthIp" id="30pFmTiprSe" role="2Oq$k0" />
            <node concept="2XshWL" id="30pFmTiprSf" role="2OqNvi">
              <ref role="2WH_rO" node="30pFmTipmw_" resolve="testRequestResponse" />
              <node concept="37vLTw" id="30pFmTiprSg" role="2XxRq1">
                <ref role="3cqZAo" node="30pFmTipr3o" resolve="url" />
              </node>
              <node concept="Xl_RD" id="30pFmTiprSh" role="2XxRq1">
                <property role="Xl_RC" value="GET" />
              </node>
              <node concept="3cmrfG" id="30pFmTiprSi" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="Xl_RD" id="30pFmTiprSj" role="2XxRq1">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="30pFmTir5iP" role="1SL9yI">
      <property role="TrG5h" value="testRHAnyMethod" />
      <node concept="3cqZAl" id="30pFmTir5iQ" role="3clF45" />
      <node concept="3clFbS" id="30pFmTir5iR" role="3clF47">
        <node concept="3cpWs8" id="30pFmTir5iS" role="3cqZAp">
          <node concept="3cpWsn" id="30pFmTir5iT" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="30pFmTir5iU" role="1tU5fm" />
            <node concept="2OqwBi" id="30pFmTir5iV" role="33vP2m">
              <node concept="2WthIp" id="30pFmTir5iW" role="2Oq$k0" />
              <node concept="2XshWL" id="30pFmTir5iX" role="2OqNvi">
                <ref role="2WH_rO" node="49_GDO7Af6L" resolve="buildRequest" />
                <node concept="Xl_RD" id="30pFmTir5iY" role="2XxRq1">
                  <property role="Xl_RC" value="/handlerTest/anyMethod" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="30pFmTir5iZ" role="3cqZAp">
          <node concept="2OqwBi" id="30pFmTir5j0" role="3clFbG">
            <node concept="2WthIp" id="30pFmTir5j1" role="2Oq$k0" />
            <node concept="2XshWL" id="30pFmTir5j2" role="2OqNvi">
              <ref role="2WH_rO" node="30pFmTipmw_" resolve="testRequestResponse" />
              <node concept="37vLTw" id="30pFmTir5j3" role="2XxRq1">
                <ref role="3cqZAo" node="30pFmTir5iT" resolve="url" />
              </node>
              <node concept="Xl_RD" id="30pFmTir5j4" role="2XxRq1">
                <property role="Xl_RC" value="POST" />
              </node>
              <node concept="3cmrfG" id="30pFmTir5j5" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="Xl_RD" id="30pFmTir5j6" role="2XxRq1">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="30pFmTir5j7" role="3cqZAp">
          <node concept="2OqwBi" id="30pFmTir5j8" role="3clFbG">
            <node concept="2WthIp" id="30pFmTir5j9" role="2Oq$k0" />
            <node concept="2XshWL" id="30pFmTir5ja" role="2OqNvi">
              <ref role="2WH_rO" node="30pFmTipmw_" resolve="testRequestResponse" />
              <node concept="37vLTw" id="30pFmTir5jb" role="2XxRq1">
                <ref role="3cqZAo" node="30pFmTir5iT" resolve="url" />
              </node>
              <node concept="Xl_RD" id="30pFmTir5jc" role="2XxRq1">
                <property role="Xl_RC" value="GET" />
              </node>
              <node concept="3cmrfG" id="30pFmTir5jd" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="Xl_RD" id="30pFmTir5je" role="2XxRq1">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="toFl8p7__z" role="1SL9yI">
      <property role="TrG5h" value="testRHNoRequiredParams" />
      <node concept="3cqZAl" id="toFl8p7__$" role="3clF45" />
      <node concept="3clFbS" id="toFl8p7__C" role="3clF47">
        <node concept="3cpWs8" id="49_GDO7AoLB" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7AoLC" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="49_GDO7AoLD" role="1tU5fm" />
            <node concept="2OqwBi" id="49_GDO7AoLE" role="33vP2m">
              <node concept="2WthIp" id="49_GDO7AoLF" role="2Oq$k0" />
              <node concept="2XshWL" id="49_GDO7AoLG" role="2OqNvi">
                <ref role="2WH_rO" node="49_GDO7Af6L" resolve="buildRequest" />
                <node concept="Xl_RD" id="49_GDO7AoLH" role="2XxRq1">
                  <property role="Xl_RC" value="/handlerTest/requiredParams" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="49_GDO7AoLI" role="3cqZAp">
          <node concept="2OqwBi" id="49_GDO7AoLJ" role="3clFbG">
            <node concept="2WthIp" id="49_GDO7AoLK" role="2Oq$k0" />
            <node concept="2XshWL" id="49_GDO7AoLL" role="2OqNvi">
              <ref role="2WH_rO" node="toFl8p7_Cw" resolve="testRequestResponse" />
              <node concept="37vLTw" id="49_GDO7AoLM" role="2XxRq1">
                <ref role="3cqZAo" node="49_GDO7AoLC" resolve="url" />
              </node>
              <node concept="3cmrfG" id="49_GDO7AI33" role="2XxRq1">
                <property role="3cmrfH" value="400" />
              </node>
              <node concept="10Nm6u" id="49_GDO7AI3$" role="2XxRq1" />
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="49_GDO7ABzL" role="1SL9yI">
      <property role="TrG5h" value="testRHRequiredParams" />
      <node concept="3cqZAl" id="49_GDO7ABzM" role="3clF45" />
      <node concept="3clFbS" id="49_GDO7ABzN" role="3clF47">
        <node concept="3cpWs8" id="49_GDO7ABzO" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7ABzP" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="49_GDO7ABzQ" role="1tU5fm" />
            <node concept="2OqwBi" id="49_GDO7ABzR" role="33vP2m">
              <node concept="2WthIp" id="49_GDO7ABzS" role="2Oq$k0" />
              <node concept="2XshWL" id="49_GDO7ABzT" role="2OqNvi">
                <ref role="2WH_rO" node="49_GDO7Af6L" resolve="buildRequest" />
                <node concept="Xl_RD" id="49_GDO7ABzU" role="2XxRq1">
                  <property role="Xl_RC" value="/handlerTest/requiredParams?param=a" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="49_GDO7ABzV" role="3cqZAp">
          <node concept="2OqwBi" id="49_GDO7ABzW" role="3clFbG">
            <node concept="2WthIp" id="49_GDO7ABzX" role="2Oq$k0" />
            <node concept="2XshWL" id="49_GDO7ABzY" role="2OqNvi">
              <ref role="2WH_rO" node="toFl8p7_Cw" resolve="testRequestResponse" />
              <node concept="37vLTw" id="49_GDO7ABzZ" role="2XxRq1">
                <ref role="3cqZAo" node="49_GDO7ABzP" resolve="url" />
              </node>
              <node concept="3cmrfG" id="49_GDO7ADc0" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="Xl_RD" id="49_GDO7ACJB" role="2XxRq1">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="49_GDO7ADhG" role="1SL9yI">
      <property role="TrG5h" value="testRHException" />
      <node concept="3cqZAl" id="49_GDO7ADhH" role="3clF45" />
      <node concept="3clFbS" id="49_GDO7ADhL" role="3clF47">
        <node concept="3cpWs8" id="49_GDO7ADDX" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7ADDY" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="49_GDO7ADDZ" role="1tU5fm" />
            <node concept="2OqwBi" id="49_GDO7ADE0" role="33vP2m">
              <node concept="2WthIp" id="49_GDO7ADE1" role="2Oq$k0" />
              <node concept="2XshWL" id="49_GDO7ADE2" role="2OqNvi">
                <ref role="2WH_rO" node="49_GDO7Af6L" resolve="buildRequest" />
                <node concept="Xl_RD" id="49_GDO7ADE3" role="2XxRq1">
                  <property role="Xl_RC" value="/handlerTest/exception" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="49_GDO7ADE4" role="3cqZAp">
          <node concept="2OqwBi" id="49_GDO7ADE5" role="3clFbG">
            <node concept="2WthIp" id="49_GDO7ADE6" role="2Oq$k0" />
            <node concept="2XshWL" id="49_GDO7ADE7" role="2OqNvi">
              <ref role="2WH_rO" node="toFl8p7_Cw" resolve="testRequestResponse" />
              <node concept="37vLTw" id="49_GDO7ADE8" role="2XxRq1">
                <ref role="3cqZAo" node="49_GDO7ADDY" resolve="url" />
              </node>
              <node concept="3cmrfG" id="49_GDO7ADE9" role="2XxRq1">
                <property role="3cmrfH" value="500" />
              </node>
              <node concept="10Nm6u" id="49_GDO7AFtX" role="2XxRq1" />
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="49_GDO7AIHo" role="1SL9yI">
      <property role="TrG5h" value="testRHTurnBack1" />
      <node concept="3cqZAl" id="49_GDO7AIHp" role="3clF45" />
      <node concept="3clFbS" id="49_GDO7AIHt" role="3clF47">
        <node concept="3cpWs8" id="49_GDO7AJbh" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7AJbk" role="3cpWs9">
            <property role="TrG5h" value="test" />
            <node concept="17QB3L" id="49_GDO7AJbf" role="1tU5fm" />
            <node concept="Xl_RD" id="49_GDO7AJr4" role="33vP2m">
              <property role="Xl_RC" value="testString" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="49_GDO7AIQj" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7AIQk" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="49_GDO7AIQl" role="1tU5fm" />
            <node concept="2OqwBi" id="49_GDO7AIQm" role="33vP2m">
              <node concept="2WthIp" id="49_GDO7AIQn" role="2Oq$k0" />
              <node concept="2XshWL" id="49_GDO7AIQo" role="2OqNvi">
                <ref role="2WH_rO" node="49_GDO7Af6L" resolve="buildRequest" />
                <node concept="3cpWs3" id="49_GDO7AN7O" role="2XxRq1">
                  <node concept="37vLTw" id="49_GDO7ANoc" role="3uHU7w">
                    <ref role="3cqZAo" node="49_GDO7AJbk" resolve="test" />
                  </node>
                  <node concept="Xl_RD" id="49_GDO7AIQp" role="3uHU7B">
                    <property role="Xl_RC" value="/handlerTest/turnBack1?param=" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="49_GDO7AIQq" role="3cqZAp">
          <node concept="2OqwBi" id="49_GDO7AIQr" role="3clFbG">
            <node concept="2WthIp" id="49_GDO7AIQs" role="2Oq$k0" />
            <node concept="2XshWL" id="49_GDO7AIQt" role="2OqNvi">
              <ref role="2WH_rO" node="toFl8p7_Cw" resolve="testRequestResponse" />
              <node concept="37vLTw" id="49_GDO7AIQu" role="2XxRq1">
                <ref role="3cqZAo" node="49_GDO7AIQk" resolve="url" />
              </node>
              <node concept="3cmrfG" id="49_GDO7AIQv" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="37vLTw" id="49_GDO7AKHf" role="2XxRq1">
                <ref role="3cqZAo" node="49_GDO7AJbk" resolve="test" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="49_GDO7AL2Z" role="1SL9yI">
      <property role="TrG5h" value="testRHTurnBack2" />
      <node concept="3cqZAl" id="49_GDO7AL30" role="3clF45" />
      <node concept="3clFbS" id="49_GDO7AL31" role="3clF47">
        <node concept="3cpWs8" id="49_GDO7AL32" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7AL33" role="3cpWs9">
            <property role="TrG5h" value="test" />
            <node concept="17QB3L" id="49_GDO7AL34" role="1tU5fm" />
            <node concept="Xl_RD" id="49_GDO7AL35" role="33vP2m">
              <property role="Xl_RC" value="testString" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="49_GDO7AL36" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7AL37" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="49_GDO7AL38" role="1tU5fm" />
            <node concept="2OqwBi" id="49_GDO7AL39" role="33vP2m">
              <node concept="2WthIp" id="49_GDO7AL3a" role="2Oq$k0" />
              <node concept="2XshWL" id="49_GDO7AL3b" role="2OqNvi">
                <ref role="2WH_rO" node="49_GDO7Af6L" resolve="buildRequest" />
                <node concept="3cpWs3" id="49_GDO7ANTc" role="2XxRq1">
                  <node concept="37vLTw" id="49_GDO7AOdR" role="3uHU7w">
                    <ref role="3cqZAo" node="49_GDO7AL33" resolve="test" />
                  </node>
                  <node concept="Xl_RD" id="49_GDO7AL3c" role="3uHU7B">
                    <property role="Xl_RC" value="/handlerTest/turnBack2?param=" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="49_GDO7AL3d" role="3cqZAp">
          <node concept="2OqwBi" id="49_GDO7AL3e" role="3clFbG">
            <node concept="2WthIp" id="49_GDO7AL3f" role="2Oq$k0" />
            <node concept="2XshWL" id="49_GDO7AL3g" role="2OqNvi">
              <ref role="2WH_rO" node="toFl8p7_Cw" resolve="testRequestResponse" />
              <node concept="37vLTw" id="49_GDO7AL3h" role="2XxRq1">
                <ref role="3cqZAo" node="49_GDO7AL37" resolve="url" />
              </node>
              <node concept="3cmrfG" id="49_GDO7AL3i" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="3cpWs3" id="49_GDO7ALwb" role="2XxRq1">
                <node concept="Xl_RD" id="49_GDO7ALwP" role="3uHU7w">
                  <property role="Xl_RC" value=" deserialized" />
                </node>
                <node concept="37vLTw" id="49_GDO7AL3j" role="3uHU7B">
                  <ref role="3cqZAo" node="49_GDO7AL33" resolve="test" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="49_GDO7ASRG" role="1SL9yI">
      <property role="TrG5h" value="testURlBuilder1" />
      <node concept="3cqZAl" id="49_GDO7ASRH" role="3clF45" />
      <node concept="3clFbS" id="49_GDO7ASRI" role="3clF47">
        <node concept="3cpWs8" id="49_GDO7ASRJ" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7ASRK" role="3cpWs9">
            <property role="TrG5h" value="test" />
            <node concept="17QB3L" id="49_GDO7ASRL" role="1tU5fm" />
            <node concept="Xl_RD" id="49_GDO7ASRM" role="33vP2m">
              <property role="Xl_RC" value="testString" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="49_GDO7ASRN" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7ASRO" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="49_GDO7ASRP" role="1tU5fm" />
            <node concept="1ZOzuk" id="49_GDO7ASRQ" role="33vP2m">
              <ref role="1ZOzuT" to="i7mp:toFl8p7vJX" resolve="RH_turnBack1" />
              <node concept="1ZOzog" id="49_GDO7ASRR" role="1ZOqJK">
                <ref role="1ZOzov" to="i7mp:toFl8p7vKl" resolve="param" />
                <node concept="37vLTw" id="49_GDO7ASRS" role="1ZOzot">
                  <ref role="3cqZAo" node="49_GDO7ASRK" resolve="test" />
                </node>
              </node>
              <node concept="1WJPY7" id="6WBmrsjCyiu" role="1WJIZB" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="49_GDO7ASRT" role="3cqZAp">
          <node concept="2OqwBi" id="49_GDO7ASRU" role="3clFbG">
            <node concept="2WthIp" id="49_GDO7ASRV" role="2Oq$k0" />
            <node concept="2XshWL" id="49_GDO7ASRW" role="2OqNvi">
              <ref role="2WH_rO" node="toFl8p7_Cw" resolve="testRequestResponse" />
              <node concept="37vLTw" id="49_GDO7ASRX" role="2XxRq1">
                <ref role="3cqZAo" node="49_GDO7ASRO" resolve="url" />
              </node>
              <node concept="3cmrfG" id="49_GDO7ASRY" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="37vLTw" id="49_GDO7ASS1" role="2XxRq1">
                <ref role="3cqZAo" node="49_GDO7ASRK" resolve="test" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="49_GDO7AO_Q" role="1SL9yI">
      <property role="TrG5h" value="testURlBuilder2" />
      <node concept="3cqZAl" id="49_GDO7AO_R" role="3clF45" />
      <node concept="3clFbS" id="49_GDO7AO_S" role="3clF47">
        <node concept="3cpWs8" id="49_GDO7AO_T" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7AO_U" role="3cpWs9">
            <property role="TrG5h" value="test" />
            <node concept="17QB3L" id="49_GDO7AO_V" role="1tU5fm" />
            <node concept="Xl_RD" id="49_GDO7AO_W" role="33vP2m">
              <property role="Xl_RC" value="testString" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="49_GDO7AO_X" role="3cqZAp">
          <node concept="3cpWsn" id="49_GDO7AO_Y" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="49_GDO7AO_Z" role="1tU5fm" />
            <node concept="1ZOzuk" id="49_GDO7AQVM" role="33vP2m">
              <ref role="1ZOzuT" to="i7mp:toFl8p7wyV" resolve="RH_turnBack2" />
              <node concept="1ZOzog" id="49_GDO7ARA1" role="1ZOqJK">
                <ref role="1ZOzov" to="i7mp:toFl8p7wzv" resolve="param" />
                <node concept="37vLTw" id="49_GDO7ARVr" role="1ZOzot">
                  <ref role="3cqZAo" node="49_GDO7AO_U" resolve="test" />
                </node>
              </node>
              <node concept="1WJPY7" id="6WBmrsjCwYv" role="1WJIZB" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="49_GDO7AOA6" role="3cqZAp">
          <node concept="2OqwBi" id="49_GDO7AOA7" role="3clFbG">
            <node concept="2WthIp" id="49_GDO7AOA8" role="2Oq$k0" />
            <node concept="2XshWL" id="49_GDO7AOA9" role="2OqNvi">
              <ref role="2WH_rO" node="toFl8p7_Cw" resolve="testRequestResponse" />
              <node concept="37vLTw" id="49_GDO7AOAa" role="2XxRq1">
                <ref role="3cqZAo" node="49_GDO7AO_Y" resolve="url" />
              </node>
              <node concept="3cmrfG" id="49_GDO7AOAb" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="3cpWs3" id="49_GDO7AOAc" role="2XxRq1">
                <node concept="Xl_RD" id="49_GDO7AOAd" role="3uHU7w">
                  <property role="Xl_RC" value=" serialized deserialized" />
                </node>
                <node concept="37vLTw" id="49_GDO7AOAe" role="3uHU7B">
                  <ref role="3cqZAo" node="49_GDO7AO_U" resolve="test" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="6WBmrsjDVCp" role="1SL9yI">
      <property role="TrG5h" value="testRHConflicts" />
      <node concept="3cqZAl" id="6WBmrsjDVCq" role="3clF45" />
      <node concept="3clFbS" id="6WBmrsjDVCu" role="3clF47">
        <node concept="3clFbF" id="6WBmrsjE29e" role="3cqZAp">
          <node concept="2YIFZM" id="6WBmrsjE2aM" role="3clFbG">
            <ref role="37wK5l" to="i7mp:6WBmrsjDSzL" resolve="reset" />
            <ref role="1Pybhc" to="i7mp:6WBmrsjDS1L" resolve="PingStorage" />
          </node>
        </node>
        <node concept="3cpWs8" id="6WBmrsjDWxS" role="3cqZAp">
          <node concept="3cpWsn" id="6WBmrsjDWxV" role="3cpWs9">
            <property role="TrG5h" value="url" />
            <node concept="17QB3L" id="6WBmrsjDWxR" role="1tU5fm" />
            <node concept="2OqwBi" id="6WBmrsjDXdo" role="33vP2m">
              <node concept="2WthIp" id="6WBmrsjDXd8" role="2Oq$k0" />
              <node concept="2XshWL" id="6WBmrsjDXSn" role="2OqNvi">
                <ref role="2WH_rO" node="49_GDO7Af6L" resolve="buildRequest" />
                <node concept="Xl_RD" id="6WBmrsjDXSP" role="2XxRq1">
                  <property role="Xl_RC" value="/handlerTest/conflict" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="6WBmrsjDYCl" role="3cqZAp">
          <node concept="2OqwBi" id="6WBmrsjDZjt" role="3clFbG">
            <node concept="2WthIp" id="6WBmrsjDYCj" role="2Oq$k0" />
            <node concept="2XshWL" id="6WBmrsjDZk0" role="2OqNvi">
              <ref role="2WH_rO" node="toFl8p7_Cw" resolve="testRequestResponse" />
              <node concept="37vLTw" id="6WBmrsjDZnO" role="2XxRq1">
                <ref role="3cqZAo" node="6WBmrsjDWxV" resolve="url" />
              </node>
              <node concept="3cmrfG" id="6WBmrsjDZo$" role="2XxRq1">
                <property role="3cmrfH" value="200" />
              </node>
              <node concept="Xl_RD" id="6WBmrsjE03W" role="2XxRq1">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="6WBmrsjE2by" role="3cqZAp" />
        <node concept="3SKdUt" id="6WBmrsjE2d0" role="3cqZAp">
          <node concept="1PaTwC" id="ATZLwXoqf_" role="1aUNEU">
            <node concept="3oM_SD" id="ATZLwXoqfA" role="1PaTwD">
              <property role="3oM_SC" value="If" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfB" role="1PaTwD">
              <property role="3oM_SC" value="request" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfC" role="1PaTwD">
              <property role="3oM_SC" value="handlers" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfD" role="1PaTwD">
              <property role="3oM_SC" value="conflict" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfE" role="1PaTwD">
              <property role="3oM_SC" value="with" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfF" role="1PaTwD">
              <property role="3oM_SC" value="each" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfG" role="1PaTwD">
              <property role="3oM_SC" value="other," />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfH" role="1PaTwD">
              <property role="3oM_SC" value="only" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfI" role="1PaTwD">
              <property role="3oM_SC" value="one" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfJ" role="1PaTwD">
              <property role="3oM_SC" value="of" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfK" role="1PaTwD">
              <property role="3oM_SC" value="them" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfL" role="1PaTwD">
              <property role="3oM_SC" value="should" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfM" role="1PaTwD">
              <property role="3oM_SC" value="handle" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfN" role="1PaTwD">
              <property role="3oM_SC" value="incoming" />
            </node>
            <node concept="3oM_SD" id="ATZLwXoqfO" role="1PaTwD">
              <property role="3oM_SC" value="request" />
            </node>
          </node>
        </node>
        <node concept="3vlDli" id="6WBmrsjE0KE" role="3cqZAp">
          <node concept="2YIFZM" id="6WBmrsjE1sV" role="3tpDZB">
            <ref role="37wK5l" to="i7mp:6WBmrsjDT9C" resolve="pingCount" />
            <ref role="1Pybhc" to="i7mp:6WBmrsjDS1L" resolve="PingStorage" />
          </node>
          <node concept="3cmrfG" id="6WBmrsjE2b9" role="3tpDZA">
            <property role="3cmrfH" value="1" />
          </node>
        </node>
      </node>
    </node>
    <node concept="0EjCn" id="1zPxZDfuE7y" role="0EEgL">
      <node concept="3clFbS" id="1zPxZDfuE7z" role="2VODD2">
        <node concept="3clFbF" id="1zPxZDfuF7U" role="3cqZAp">
          <node concept="2OqwBi" id="1zPxZDfuFd0" role="3clFbG">
            <node concept="2YIFZM" id="1zPxZDfuF8x" role="2Oq$k0">
              <ref role="37wK5l" to="e5vs:~BuiltInServerManager.getInstance()" resolve="getInstance" />
              <ref role="1Pybhc" to="e5vs:~BuiltInServerManager" resolve="BuiltInServerManager" />
            </node>
            <node concept="liA8E" id="1zPxZDfuG5G" role="2OqNvi">
              <ref role="37wK5l" to="e5vs:~BuiltInServerManager.waitForStart()" resolve="waitForStart" />
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="7XG5B_GS0OG" role="3cqZAp">
          <node concept="1PaTwC" id="7XG5B_GS0OH" role="1aUNEU">
            <node concept="3oM_SD" id="7XG5B_GS0Rb" role="1PaTwD">
              <property role="3oM_SC" value="Without" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS0Sb" role="1PaTwD">
              <property role="3oM_SC" value="this" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS0Tc" role="1PaTwD">
              <property role="3oM_SC" value="option" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS1ai" role="1PaTwD">
              <property role="3oM_SC" value="DefaultWebServerPathHandler.process()" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS1bl" role="1PaTwD">
              <property role="3oM_SC" value="will" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS1mt" role="1PaTwD">
              <property role="3oM_SC" value="process" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS1pv" role="1PaTwD">
              <property role="3oM_SC" value="all" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS1pC" role="1PaTwD">
              <property role="3oM_SC" value="unhandled" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS55d" role="1PaTwD">
              <property role="3oM_SC" value="requests" />
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="7XG5B_GS1xn" role="3cqZAp">
          <node concept="1PaTwC" id="7XG5B_GS1x9" role="1aUNEU">
            <node concept="3oM_SD" id="7XG5B_GS4ZO" role="1PaTwD">
              <property role="3oM_SC" value="resulting" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS1Rm" role="1PaTwD">
              <property role="3oM_SC" value="in" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS1Tl" role="1PaTwD">
              <property role="3oM_SC" value="UNAUTHORIZED" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS1RV" role="1PaTwD">
              <property role="3oM_SC" value="(401)" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS22p" role="1PaTwD">
              <property role="3oM_SC" value="HTTP" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS278" role="1PaTwD">
              <property role="3oM_SC" value="status" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS58x" role="1PaTwD">
              <property role="3oM_SC" value="code." />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS5cT" role="1PaTwD">
              <property role="3oM_SC" value="This" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS2G0" role="1PaTwD">
              <property role="3oM_SC" value="test" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS2HZ" role="1PaTwD">
              <property role="3oM_SC" value="was" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS2Ss" role="1PaTwD">
              <property role="3oM_SC" value="originally" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS2I3" role="1PaTwD">
              <property role="3oM_SC" value="written" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS2K4" role="1PaTwD">
              <property role="3oM_SC" value="with" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS2L8" role="1PaTwD">
              <property role="3oM_SC" value="the" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS2Lf" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="7XG5B_GS5fT" role="3cqZAp">
          <node concept="1PaTwC" id="7XG5B_GS5fv" role="1aUNEU">
            <node concept="3oM_SD" id="7XG5B_GS5fu" role="1PaTwD">
              <property role="3oM_SC" value="assumption" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS2Nj" role="1PaTwD">
              <property role="3oM_SC" value="that" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS319" role="1PaTwD">
              <property role="3oM_SC" value="HTTP" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS36A" role="1PaTwD">
              <property role="3oM_SC" value="404" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS37N" role="1PaTwD">
              <property role="3oM_SC" value="status" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS391" role="1PaTwD">
              <property role="3oM_SC" value="(not" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS3be" role="1PaTwD">
              <property role="3oM_SC" value="found)" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS32j" role="1PaTwD">
              <property role="3oM_SC" value="will" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS5no" role="1PaTwD">
              <property role="3oM_SC" value="be" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS5nY" role="1PaTwD">
              <property role="3oM_SC" value="returned" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS3mT" role="1PaTwD">
              <property role="3oM_SC" value="in" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS3mY" role="1PaTwD">
              <property role="3oM_SC" value="this" />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS3o2" role="1PaTwD">
              <property role="3oM_SC" value="case." />
            </node>
            <node concept="3oM_SD" id="7XG5B_GS5GX" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="6FGmTJrTo0F" role="3cqZAp">
          <node concept="1PaTwC" id="6FGmTJrTo0G" role="1aUNEU">
            <node concept="3oM_SD" id="6FGmTJrTo0H" role="1PaTwD">
              <property role="3oM_SC" value="see" />
            </node>
            <node concept="3oM_SD" id="6FGmTJrTo1N" role="1PaTwD">
              <property role="3oM_SC" value="#testRequestResponse" />
            </node>
            <node concept="3oM_SD" id="6FGmTJrTo5p" role="1PaTwD">
              <property role="3oM_SC" value="below" />
            </node>
          </node>
        </node>
        <node concept="1X3_iC" id="6FGmTJrTnMe" role="lGtFl">
          <property role="3V$3am" value="statement" />
          <property role="3V$3ak" value="f3061a53-9226-4cc5-a443-f952ceaf5816/1068580123136/1068581517665" />
          <node concept="3clFbF" id="7XG5B_GRZC4" role="8Wnug">
            <node concept="37vLTI" id="7XG5B_GS0Cx" role="3clFbG">
              <node concept="3clFbT" id="7XG5B_GS0F7" role="37vLTx">
                <property role="3clFbU" value="true" />
              </node>
              <node concept="2OqwBi" id="7XG5B_GRZUd" role="37vLTJ">
                <node concept="2YIFZM" id="7XG5B_GRZHJ" role="2Oq$k0">
                  <ref role="37wK5l" to="l13r:~BuiltInServerOptions.getInstance()" resolve="getInstance" />
                  <ref role="1Pybhc" to="l13r:~BuiltInServerOptions" resolve="BuiltInServerOptions" />
                </node>
                <node concept="2OwXpG" id="7XG5B_GS0fV" role="2OqNvi">
                  <ref role="2Oxat5" to="l13r:~BuiltInServerOptions.allowUnsignedRequests" resolve="allowUnsignedRequests" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="1lH9Xt" id="4RAMNF6FIui">
    <property role="3DII0k" value="2hh8MJdVwqT/none" />
    <property role="TrG5h" value="TestGetProjectForNode" />
    <node concept="1LZb2c" id="4RAMNF6FIuj" role="1SL9yI">
      <property role="TrG5h" value="testBundledModuleFallbackToProvidedProject" />
      <node concept="3cqZAl" id="4RAMNF6FIuk" role="3clF45" />
      <node concept="3clFbS" id="4RAMNF6FQgt" role="3clF47">
        <node concept="3cpWs8" id="4RAMNF6FQfy" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FQfx" role="3cpWs9">
            <property role="TrG5h" value="fixture" />
            <node concept="3uibUv" id="4RAMNF6FQfz" role="1tU5fm">
              <ref role="3uigEE" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
            </node>
            <node concept="2ShNRf" id="4RAMNF6FQCc" role="33vP2m">
              <node concept="1pGfFk" id="4RAMNF6FQCr" role="2ShVmc">
                <ref role="37wK5l" to="i7mp:4RAMNF6FuOh" resolve="NodeAccessTestFixture" />
                <node concept="2OqwBi" id="4RAMNF6FQEy" role="37wK5m">
                  <node concept="2YIFZM" id="4RAMNF6FQD8" role="2Oq$k0">
                    <ref role="1Pybhc" to="3a50:~MPSCoreComponents" resolve="MPSCoreComponents" />
                    <ref role="37wK5l" to="3a50:~MPSCoreComponents.getInstance()" resolve="getInstance" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FQEz" role="2OqNvi">
                    <ref role="37wK5l" to="3a50:~MPSCoreComponents.getPlatform()" resolve="getPlatform" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3J1_TO" id="4RAMNF6FQgr" role="3cqZAp">
          <node concept="1wplmZ" id="4RAMNF6FQgs" role="1zxBo6">
            <node concept="3clFbS" id="4RAMNF6FQgo" role="1wplMD">
              <node concept="3clFbF" id="4RAMNF6FQgp" role="3cqZAp">
                <node concept="2OqwBi" id="4RAMNF6FQDj" role="3clFbG">
                  <node concept="37vLTw" id="4RAMNF6FQCu" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FQfx" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FQDk" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuUU" resolve="close" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="4RAMNF6FQfC" role="1zxBo7">
            <node concept="3cpWs8" id="4RAMNF6FQfE" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FQfD" role="3cpWs9">
                <property role="TrG5h" value="projectA" />
                <node concept="3uibUv" id="4RAMNF6FQfF" role="1tU5fm">
                  <ref role="3uigEE" to="i7mp:4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FQDv" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FQCw" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FQfx" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FQDw" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuOT" resolve="createProject" />
                    <node concept="Xl_RD" id="4RAMNF6FQDx" role="37wK5m">
                      <property role="Xl_RC" value="projectA" />
                    </node>
                    <node concept="3clFbT" id="4RAMNF6FQDy" role="37wK5m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FQfK" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FQfJ" role="3cpWs9">
                <property role="TrG5h" value="projectB" />
                <node concept="3uibUv" id="4RAMNF6FQfL" role="1tU5fm">
                  <ref role="3uigEE" to="i7mp:4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FQDH" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FQC$" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FQfx" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FQDI" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuOT" resolve="createProject" />
                    <node concept="Xl_RD" id="4RAMNF6FQDJ" role="37wK5m">
                      <property role="Xl_RC" value="projectB" />
                    </node>
                    <node concept="3clFbT" id="4RAMNF6FQDK" role="37wK5m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FQfQ" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FQfP" role="3cpWs9">
                <property role="TrG5h" value="bundledModule" />
                <node concept="3uibUv" id="4RAMNF6FQfR" role="1tU5fm">
                  <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FQDV" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FQCC" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FQfx" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FQDW" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuQV" resolve="createNonProjectSolution" />
                    <node concept="Xl_RD" id="4RAMNF6FQDX" role="37wK5m">
                      <property role="Xl_RC" value="bundled.module" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FQfV" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FQfU" role="3cpWs9">
                <property role="TrG5h" value="bundledModel" />
                <node concept="3uibUv" id="4RAMNF6FQfW" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FQE8" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FQCF" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FQfx" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FQE9" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuU7" resolve="registerModel" />
                    <node concept="37vLTw" id="4RAMNF6FQEa" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FQfP" resolve="bundledModule" />
                    </node>
                    <node concept="2YIFZM" id="4RAMNF6FQE$" role="37wK5m">
                      <ref role="1Pybhc" to="w1kc:~SModelId" resolve="SModelId" />
                      <ref role="37wK5l" to="w1kc:~SModelId.generate()" resolve="generate" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FQEc" role="37wK5m">
                      <property role="Xl_RC" value="bundled.model" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FQg2" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FQg1" role="3cpWs9">
                <property role="TrG5h" value="bundledNodeRef" />
                <node concept="3uibUv" id="4RAMNF6FQg3" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FQCK" role="33vP2m">
                  <ref role="1Pybhc" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuUJ" resolve="nodeRef" />
                  <node concept="37vLTw" id="4RAMNF6FQCL" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FQfU" resolve="bundledModel" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FQg6" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FQCM" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FQCN" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FQfD" resolve="projectA" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FQEd" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FQEe" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FQfD" resolve="projectA" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FQEf" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FQg1" resolve="bundledNodeRef" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FQgc" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FQCR" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FQCS" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FQfJ" resolve="projectB" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FQEg" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FQEh" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FQfJ" resolve="projectB" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FQEi" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FQg1" resolve="bundledNodeRef" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FQgi" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FQCW" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertNull(java.lang.Object)" resolve="assertNull" />
                <node concept="2YIFZM" id="4RAMNF6FQEj" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="10Nm6u" id="4RAMNF6FQEk" role="37wK5m" />
                  <node concept="37vLTw" id="4RAMNF6FQEl" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FQg1" resolve="bundledNodeRef" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="4RAMNF6FIum" role="1SL9yI">
      <property role="TrG5h" value="testRoutingToOwningOpenProject" />
      <node concept="3cqZAl" id="4RAMNF6FIun" role="3clF45" />
      <node concept="3clFbS" id="4RAMNF6FRki" role="3clF47">
        <node concept="3cpWs8" id="4RAMNF6FRix" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FRiw" role="3cpWs9">
            <property role="TrG5h" value="fixture" />
            <node concept="3uibUv" id="4RAMNF6FRiy" role="1tU5fm">
              <ref role="3uigEE" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
            </node>
            <node concept="2ShNRf" id="4RAMNF6FRkr" role="33vP2m">
              <node concept="1pGfFk" id="4RAMNF6FRkE" role="2ShVmc">
                <ref role="37wK5l" to="i7mp:4RAMNF6FuOh" resolve="NodeAccessTestFixture" />
                <node concept="2OqwBi" id="4RAMNF6FRoA" role="37wK5m">
                  <node concept="2YIFZM" id="4RAMNF6FRlX" role="2Oq$k0">
                    <ref role="1Pybhc" to="3a50:~MPSCoreComponents" resolve="MPSCoreComponents" />
                    <ref role="37wK5l" to="3a50:~MPSCoreComponents.getInstance()" resolve="getInstance" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FRoB" role="2OqNvi">
                    <ref role="37wK5l" to="3a50:~MPSCoreComponents.getPlatform()" resolve="getPlatform" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3J1_TO" id="4RAMNF6FRkg" role="3cqZAp">
          <node concept="1wplmZ" id="4RAMNF6FRkh" role="1zxBo6">
            <node concept="3clFbS" id="4RAMNF6FRkd" role="1wplMD">
              <node concept="3clFbF" id="4RAMNF6FRke" role="3cqZAp">
                <node concept="2OqwBi" id="4RAMNF6FRm8" role="3clFbG">
                  <node concept="37vLTw" id="4RAMNF6FRkH" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FRiw" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FRm9" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuUU" resolve="close" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="4RAMNF6FRiB" role="1zxBo7">
            <node concept="3cpWs8" id="4RAMNF6FRiD" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FRiC" role="3cpWs9">
                <property role="TrG5h" value="projectA" />
                <node concept="3uibUv" id="4RAMNF6FRiE" role="1tU5fm">
                  <ref role="3uigEE" to="i7mp:4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FRmk" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FRkJ" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FRiw" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FRml" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuOT" resolve="createProject" />
                    <node concept="Xl_RD" id="4RAMNF6FRmm" role="37wK5m">
                      <property role="Xl_RC" value="projectA" />
                    </node>
                    <node concept="3clFbT" id="4RAMNF6FRmn" role="37wK5m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FRiJ" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FRiI" role="3cpWs9">
                <property role="TrG5h" value="projectB" />
                <node concept="3uibUv" id="4RAMNF6FRiK" role="1tU5fm">
                  <ref role="3uigEE" to="i7mp:4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FRmy" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FRkN" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FRiw" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FRmz" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuOT" resolve="createProject" />
                    <node concept="Xl_RD" id="4RAMNF6FRm$" role="37wK5m">
                      <property role="Xl_RC" value="projectB" />
                    </node>
                    <node concept="3clFbT" id="4RAMNF6FRm_" role="37wK5m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FRiP" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FRiO" role="3cpWs9">
                <property role="TrG5h" value="moduleA" />
                <node concept="3uibUv" id="4RAMNF6FRiQ" role="1tU5fm">
                  <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FRmK" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FRkR" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FRiw" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FRmL" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuPl" resolve="createProjectSolution" />
                    <node concept="37vLTw" id="4RAMNF6FRmM" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FRiC" resolve="projectA" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FRmN" role="37wK5m">
                      <property role="Xl_RC" value="moduleA" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FRiV" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FRiU" role="3cpWs9">
                <property role="TrG5h" value="moduleB" />
                <node concept="3uibUv" id="4RAMNF6FRiW" role="1tU5fm">
                  <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FRmY" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FRkV" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FRiw" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FRmZ" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuPl" resolve="createProjectSolution" />
                    <node concept="37vLTw" id="4RAMNF6FRn0" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FRiI" resolve="projectB" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FRn1" role="37wK5m">
                      <property role="Xl_RC" value="moduleB" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FRj1" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FRj0" role="3cpWs9">
                <property role="TrG5h" value="sharedModule" />
                <node concept="3uibUv" id="4RAMNF6FRj2" role="1tU5fm">
                  <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FRnc" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FRkZ" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FRiw" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FRnd" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuPl" resolve="createProjectSolution" />
                    <node concept="37vLTw" id="4RAMNF6FRne" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FRiC" resolve="projectA" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FRnf" role="37wK5m">
                      <property role="Xl_RC" value="sharedModule" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FRj6" role="3cqZAp">
              <node concept="2OqwBi" id="4RAMNF6FRnq" role="3clFbG">
                <node concept="37vLTw" id="4RAMNF6FRl3" role="2Oq$k0">
                  <ref role="3cqZAo" node="4RAMNF6FRiw" resolve="fixture" />
                </node>
                <node concept="liA8E" id="4RAMNF6FRnr" role="2OqNvi">
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuQ_" resolve="attachExistingModule" />
                  <node concept="37vLTw" id="4RAMNF6FRns" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRiI" resolve="projectB" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FRnt" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRj0" resolve="sharedModule" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FRjb" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FRja" role="3cpWs9">
                <property role="TrG5h" value="modelA" />
                <node concept="3uibUv" id="4RAMNF6FRjc" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FRnC" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FRl7" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FRiw" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FRnD" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuU7" resolve="registerModel" />
                    <node concept="37vLTw" id="4RAMNF6FRnE" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FRiO" resolve="moduleA" />
                    </node>
                    <node concept="2YIFZM" id="4RAMNF6FRoC" role="37wK5m">
                      <ref role="1Pybhc" to="w1kc:~SModelId" resolve="SModelId" />
                      <ref role="37wK5l" to="w1kc:~SModelId.generate()" resolve="generate" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FRnG" role="37wK5m">
                      <property role="Xl_RC" value="modelA" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FRji" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FRjh" role="3cpWs9">
                <property role="TrG5h" value="modelB" />
                <node concept="3uibUv" id="4RAMNF6FRjj" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FRnR" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FRlc" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FRiw" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FRnS" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuU7" resolve="registerModel" />
                    <node concept="37vLTw" id="4RAMNF6FRnT" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FRiU" resolve="moduleB" />
                    </node>
                    <node concept="2YIFZM" id="4RAMNF6FRoD" role="37wK5m">
                      <ref role="1Pybhc" to="w1kc:~SModelId" resolve="SModelId" />
                      <ref role="37wK5l" to="w1kc:~SModelId.generate()" resolve="generate" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FRnV" role="37wK5m">
                      <property role="Xl_RC" value="modelB" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FRjp" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FRjo" role="3cpWs9">
                <property role="TrG5h" value="sharedModel" />
                <node concept="3uibUv" id="4RAMNF6FRjq" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FRo6" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FRlh" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FRiw" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FRo7" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuU7" resolve="registerModel" />
                    <node concept="37vLTw" id="4RAMNF6FRo8" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FRj0" resolve="sharedModule" />
                    </node>
                    <node concept="2YIFZM" id="4RAMNF6FRoE" role="37wK5m">
                      <ref role="1Pybhc" to="w1kc:~SModelId" resolve="SModelId" />
                      <ref role="37wK5l" to="w1kc:~SModelId.generate()" resolve="generate" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FRoa" role="37wK5m">
                      <property role="Xl_RC" value="sharedModel" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FRjw" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FRjv" role="3cpWs9">
                <property role="TrG5h" value="nodeInA" />
                <node concept="3uibUv" id="4RAMNF6FRjx" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FRlm" role="33vP2m">
                  <ref role="1Pybhc" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuUJ" resolve="nodeRef" />
                  <node concept="37vLTw" id="4RAMNF6FRln" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRja" resolve="modelA" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FRj_" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FRj$" role="3cpWs9">
                <property role="TrG5h" value="nodeInB" />
                <node concept="3uibUv" id="4RAMNF6FRjA" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FRlo" role="33vP2m">
                  <ref role="1Pybhc" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuUJ" resolve="nodeRef" />
                  <node concept="37vLTw" id="4RAMNF6FRlp" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRjh" resolve="modelB" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FRjE" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FRjD" role="3cpWs9">
                <property role="TrG5h" value="nodeInShared" />
                <node concept="3uibUv" id="4RAMNF6FRjF" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FRlq" role="33vP2m">
                  <ref role="1Pybhc" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuUJ" resolve="nodeRef" />
                  <node concept="37vLTw" id="4RAMNF6FRlr" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRjo" resolve="sharedModel" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FRjI" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FRls" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FRlt" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FRiI" resolve="projectB" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FRob" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FRoc" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRiC" resolve="projectA" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FRod" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRj$" resolve="nodeInB" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FRjO" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FRlx" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FRly" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FRiI" resolve="projectB" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FRoe" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="10Nm6u" id="4RAMNF6FRof" role="37wK5m" />
                  <node concept="37vLTw" id="4RAMNF6FRog" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRj$" resolve="nodeInB" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FRjU" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FRlA" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FRlB" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FRiC" resolve="projectA" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FRoh" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FRoi" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRiC" resolve="projectA" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FRoj" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRjv" resolve="nodeInA" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FRk0" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FRlF" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FRlG" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FRiC" resolve="projectA" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FRok" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FRol" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRiC" resolve="projectA" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FRom" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRjD" resolve="nodeInShared" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FRk6" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FRlK" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FRlL" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FRiI" resolve="projectB" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FRon" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FRoo" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRiI" resolve="projectB" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FRop" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FRjD" resolve="nodeInShared" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="4RAMNF6FIup" role="1SL9yI">
      <property role="TrG5h" value="testLanguageOwnedGeneratorModule" />
      <node concept="3cqZAl" id="4RAMNF6FIuq" role="3clF45" />
      <node concept="3clFbS" id="4RAMNF6FSCl" role="3clF47">
        <node concept="3cpWs8" id="4RAMNF6FSBf" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FSBe" role="3cpWs9">
            <property role="TrG5h" value="fixture" />
            <node concept="3uibUv" id="4RAMNF6FSBg" role="1tU5fm">
              <ref role="3uigEE" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
            </node>
            <node concept="2ShNRf" id="4RAMNF6FSCA" role="33vP2m">
              <node concept="1pGfFk" id="4RAMNF6FSCP" role="2ShVmc">
                <ref role="37wK5l" to="i7mp:4RAMNF6FuOh" resolve="NodeAccessTestFixture" />
                <node concept="2OqwBi" id="4RAMNF6FSFj" role="37wK5m">
                  <node concept="2YIFZM" id="4RAMNF6FSDF" role="2Oq$k0">
                    <ref role="1Pybhc" to="3a50:~MPSCoreComponents" resolve="MPSCoreComponents" />
                    <ref role="37wK5l" to="3a50:~MPSCoreComponents.getInstance()" resolve="getInstance" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FSFk" role="2OqNvi">
                    <ref role="37wK5l" to="3a50:~MPSCoreComponents.getPlatform()" resolve="getPlatform" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3J1_TO" id="4RAMNF6FSCj" role="3cqZAp">
          <node concept="1wplmZ" id="4RAMNF6FSCk" role="1zxBo6">
            <node concept="3clFbS" id="4RAMNF6FSCg" role="1wplMD">
              <node concept="3clFbF" id="4RAMNF6FSCh" role="3cqZAp">
                <node concept="2OqwBi" id="4RAMNF6FSDQ" role="3clFbG">
                  <node concept="37vLTw" id="4RAMNF6FSCS" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FSBe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FSDR" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuUU" resolve="close" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="4RAMNF6FSBl" role="1zxBo7">
            <node concept="3cpWs8" id="4RAMNF6FSBn" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FSBm" role="3cpWs9">
                <property role="TrG5h" value="projectA" />
                <node concept="3uibUv" id="4RAMNF6FSBo" role="1tU5fm">
                  <ref role="3uigEE" to="i7mp:4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FSE2" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FSCU" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FSBe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FSE3" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuOT" resolve="createProject" />
                    <node concept="Xl_RD" id="4RAMNF6FSE4" role="37wK5m">
                      <property role="Xl_RC" value="projectA" />
                    </node>
                    <node concept="3clFbT" id="4RAMNF6FSE5" role="37wK5m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FSBt" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FSBs" role="3cpWs9">
                <property role="TrG5h" value="projectB" />
                <node concept="3uibUv" id="4RAMNF6FSBu" role="1tU5fm">
                  <ref role="3uigEE" to="i7mp:4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FSEg" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FSCY" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FSBe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FSEh" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuOT" resolve="createProject" />
                    <node concept="Xl_RD" id="4RAMNF6FSEi" role="37wK5m">
                      <property role="Xl_RC" value="projectB" />
                    </node>
                    <node concept="3clFbT" id="4RAMNF6FSEj" role="37wK5m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FSBz" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FSBy" role="3cpWs9">
                <property role="TrG5h" value="genB" />
                <node concept="3uibUv" id="4RAMNF6FSB$" role="1tU5fm">
                  <ref role="3uigEE" to="w1kc:~Generator" resolve="Generator" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FSEu" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FSD2" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FSBe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FSEv" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuSd" resolve="createLanguageWithOwnedGenerator" />
                    <node concept="37vLTw" id="4RAMNF6FSEw" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FSBs" resolve="projectB" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FSEx" role="37wK5m">
                      <property role="Xl_RC" value="langB" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FSBD" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FSBC" role="3cpWs9">
                <property role="TrG5h" value="genModelB" />
                <node concept="3uibUv" id="4RAMNF6FSBE" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FSEG" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FSD6" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FSBe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FSEH" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuU7" resolve="registerModel" />
                    <node concept="37vLTw" id="4RAMNF6FSEI" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FSBy" resolve="genB" />
                    </node>
                    <node concept="2YIFZM" id="4RAMNF6FSFl" role="37wK5m">
                      <ref role="1Pybhc" to="w1kc:~SModelId" resolve="SModelId" />
                      <ref role="37wK5l" to="w1kc:~SModelId.generate()" resolve="generate" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FSEK" role="37wK5m">
                      <property role="Xl_RC" value="langB.generator.templates@generator" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FSBK" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FSBJ" role="3cpWs9">
                <property role="TrG5h" value="genNodeRef" />
                <node concept="3uibUv" id="4RAMNF6FSBL" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FSDb" role="33vP2m">
                  <ref role="1Pybhc" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuUJ" resolve="nodeRef" />
                  <node concept="37vLTw" id="4RAMNF6FSDc" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FSBC" resolve="genModelB" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FSBO" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FSDd" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertFalse(boolean)" resolve="assertFalse" />
                <node concept="2OqwBi" id="4RAMNF6FSJ6" role="37wK5m">
                  <node concept="2OqwBi" id="4RAMNF6FSFB" role="2Oq$k0">
                    <node concept="37vLTw" id="4RAMNF6FSET" role="2Oq$k0">
                      <ref role="3cqZAo" node="4RAMNF6FSBs" resolve="projectB" />
                    </node>
                    <node concept="liA8E" id="4RAMNF6FSFC" role="2OqNvi">
                      <ref role="37wK5l" to="z1c3:~ProjectBase.getProjectModules()" resolve="getProjectModules" />
                    </node>
                  </node>
                  <node concept="liA8E" id="4RAMNF6FSJ7" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.contains(java.lang.Object)" resolve="contains" />
                    <node concept="37vLTw" id="4RAMNF6FSJ8" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FSBy" resolve="genB" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FSBT" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FSDh" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertTrue(boolean)" resolve="assertTrue" />
                <node concept="2OqwBi" id="4RAMNF6FSFM" role="37wK5m">
                  <node concept="37vLTw" id="4RAMNF6FSEV" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FSBs" resolve="projectB" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FSFN" role="2OqNvi">
                    <ref role="37wK5l" to="z1c3:~ProjectBase.isProjectModule(org.jetbrains.mps.openapi.module.SModule)" resolve="isProjectModule" />
                    <node concept="37vLTw" id="4RAMNF6FSFO" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FSBy" resolve="genB" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FSBX" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FSDk" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FSDl" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FSBs" resolve="projectB" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FSEY" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FSEZ" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FSBm" resolve="projectA" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FSF0" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FSBJ" resolve="genNodeRef" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FSC3" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FSDp" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FSDq" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FSBs" resolve="projectB" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FSF1" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FSF2" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FSBs" resolve="projectB" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FSF3" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FSBJ" resolve="genNodeRef" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FSC9" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FSDu" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FSDv" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FSBs" resolve="projectB" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FSF4" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="10Nm6u" id="4RAMNF6FSF5" role="37wK5m" />
                  <node concept="37vLTw" id="4RAMNF6FSF6" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FSBJ" resolve="genNodeRef" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="4RAMNF6FIus" role="1SL9yI">
      <property role="TrG5h" value="testForeignSModelIdDisambiguationByModuleReference" />
      <node concept="3cqZAl" id="4RAMNF6FIut" role="3clF45" />
      <node concept="3clFbS" id="4RAMNF6FUN0" role="3clF47">
        <node concept="3cpWs8" id="4RAMNF6FULf" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FULe" role="3cpWs9">
            <property role="TrG5h" value="fixture" />
            <node concept="3uibUv" id="4RAMNF6FULg" role="1tU5fm">
              <ref role="3uigEE" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
            </node>
            <node concept="2ShNRf" id="4RAMNF6FUN9" role="33vP2m">
              <node concept="1pGfFk" id="4RAMNF6FUNo" role="2ShVmc">
                <ref role="37wK5l" to="i7mp:4RAMNF6FuOh" resolve="NodeAccessTestFixture" />
                <node concept="2OqwBi" id="4RAMNF6FUR2" role="37wK5m">
                  <node concept="2YIFZM" id="4RAMNF6FUOC" role="2Oq$k0">
                    <ref role="1Pybhc" to="3a50:~MPSCoreComponents" resolve="MPSCoreComponents" />
                    <ref role="37wK5l" to="3a50:~MPSCoreComponents.getInstance()" resolve="getInstance" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FUR3" role="2OqNvi">
                    <ref role="37wK5l" to="3a50:~MPSCoreComponents.getPlatform()" resolve="getPlatform" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3J1_TO" id="4RAMNF6FUMY" role="3cqZAp">
          <node concept="1wplmZ" id="4RAMNF6FUMZ" role="1zxBo6">
            <node concept="3clFbS" id="4RAMNF6FUMV" role="1wplMD">
              <node concept="3clFbF" id="4RAMNF6FUMW" role="3cqZAp">
                <node concept="2OqwBi" id="4RAMNF6FUON" role="3clFbG">
                  <node concept="37vLTw" id="4RAMNF6FUNr" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FULe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FUOO" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuUU" resolve="close" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="4RAMNF6FULl" role="1zxBo7">
            <node concept="3cpWs8" id="4RAMNF6FULn" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FULm" role="3cpWs9">
                <property role="TrG5h" value="projectA" />
                <node concept="3uibUv" id="4RAMNF6FULo" role="1tU5fm">
                  <ref role="3uigEE" to="i7mp:4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FUOZ" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FUNt" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FULe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FUP0" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuOT" resolve="createProject" />
                    <node concept="Xl_RD" id="4RAMNF6FUP1" role="37wK5m">
                      <property role="Xl_RC" value="projectA" />
                    </node>
                    <node concept="3clFbT" id="4RAMNF6FUP2" role="37wK5m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FULt" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FULs" role="3cpWs9">
                <property role="TrG5h" value="projectB" />
                <node concept="3uibUv" id="4RAMNF6FULu" role="1tU5fm">
                  <ref role="3uigEE" to="i7mp:4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FUPd" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FUNx" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FULe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FUPe" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuOT" resolve="createProject" />
                    <node concept="Xl_RD" id="4RAMNF6FUPf" role="37wK5m">
                      <property role="Xl_RC" value="projectB" />
                    </node>
                    <node concept="3clFbT" id="4RAMNF6FUPg" role="37wK5m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FULz" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FULy" role="3cpWs9">
                <property role="TrG5h" value="moduleA" />
                <node concept="3uibUv" id="4RAMNF6FUL$" role="1tU5fm">
                  <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FUPr" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FUN_" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FULe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FUPs" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuPl" resolve="createProjectSolution" />
                    <node concept="37vLTw" id="4RAMNF6FUPt" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FULm" resolve="projectA" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FUPu" role="37wK5m">
                      <property role="Xl_RC" value="moduleA" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FULD" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FULC" role="3cpWs9">
                <property role="TrG5h" value="moduleB" />
                <node concept="3uibUv" id="4RAMNF6FULE" role="1tU5fm">
                  <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FUPD" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FUND" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FULe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FUPE" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuPl" resolve="createProjectSolution" />
                    <node concept="37vLTw" id="4RAMNF6FUPF" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FULs" resolve="projectB" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FUPG" role="37wK5m">
                      <property role="Xl_RC" value="moduleB" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FULJ" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FULI" role="3cpWs9">
                <property role="TrG5h" value="bundledModule" />
                <node concept="3uibUv" id="4RAMNF6FULK" role="1tU5fm">
                  <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FUPR" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FUNH" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FULe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FUPS" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuQV" resolve="createNonProjectSolution" />
                    <node concept="Xl_RD" id="4RAMNF6FUPT" role="37wK5m">
                      <property role="Xl_RC" value="bundledModule" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FULO" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FULN" role="3cpWs9">
                <property role="TrG5h" value="sharedForeignId" />
                <node concept="3uibUv" id="4RAMNF6FULP" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelId" resolve="SModelId" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FUNK" role="33vP2m">
                  <ref role="1Pybhc" to="w1kc:~SModelId" resolve="SModelId" />
                  <ref role="37wK5l" to="w1kc:~SModelId.foreign(java.lang.String,java.lang.String)" resolve="foreign" />
                  <node concept="Xl_RD" id="4RAMNF6FUNL" role="37wK5m">
                    <property role="Xl_RC" value="java_stub" />
                  </node>
                  <node concept="Xl_RD" id="4RAMNF6FUNM" role="37wK5m">
                    <property role="Xl_RC" value="httpsupport.test.ForeignCollision" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FULU" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FULT" role="3cpWs9">
                <property role="TrG5h" value="modelInA" />
                <node concept="3uibUv" id="4RAMNF6FULV" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FUQ4" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FUNN" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FULe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FUQ5" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuU7" resolve="registerModel" />
                    <node concept="37vLTw" id="4RAMNF6FUQ6" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FULy" resolve="moduleA" />
                    </node>
                    <node concept="37vLTw" id="4RAMNF6FUQ7" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FULN" resolve="sharedForeignId" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FUQ8" role="37wK5m">
                      <property role="Xl_RC" value="httpsupport.test.ForeignCollision@java_stub" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FUM1" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FUM0" role="3cpWs9">
                <property role="TrG5h" value="modelInB" />
                <node concept="3uibUv" id="4RAMNF6FUM2" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FUQj" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FUNS" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FULe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FUQk" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuU7" resolve="registerModel" />
                    <node concept="37vLTw" id="4RAMNF6FUQl" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FULC" resolve="moduleB" />
                    </node>
                    <node concept="37vLTw" id="4RAMNF6FUQm" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FULN" resolve="sharedForeignId" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FUQn" role="37wK5m">
                      <property role="Xl_RC" value="httpsupport.test.ForeignCollision@java_stub" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FUM8" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FUM7" role="3cpWs9">
                <property role="TrG5h" value="modelInBundled" />
                <node concept="3uibUv" id="4RAMNF6FUM9" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FUQy" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FUNX" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FULe" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FUQz" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuU7" resolve="registerModel" />
                    <node concept="37vLTw" id="4RAMNF6FUQ$" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FULI" resolve="bundledModule" />
                    </node>
                    <node concept="37vLTw" id="4RAMNF6FUQ_" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FULN" resolve="sharedForeignId" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FUQA" role="37wK5m">
                      <property role="Xl_RC" value="httpsupport.test.ForeignCollision@java_stub" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FUMf" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FUMe" role="3cpWs9">
                <property role="TrG5h" value="nodeInA" />
                <node concept="3uibUv" id="4RAMNF6FUMg" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FUO2" role="33vP2m">
                  <ref role="1Pybhc" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuUJ" resolve="nodeRef" />
                  <node concept="37vLTw" id="4RAMNF6FUO3" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FULT" resolve="modelInA" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FUMk" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FUMj" role="3cpWs9">
                <property role="TrG5h" value="nodeInB" />
                <node concept="3uibUv" id="4RAMNF6FUMl" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FUO4" role="33vP2m">
                  <ref role="1Pybhc" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuUJ" resolve="nodeRef" />
                  <node concept="37vLTw" id="4RAMNF6FUO5" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FUM0" resolve="modelInB" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FUMp" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FUMo" role="3cpWs9">
                <property role="TrG5h" value="nodeInBundled" />
                <node concept="3uibUv" id="4RAMNF6FUMq" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FUO6" role="33vP2m">
                  <ref role="1Pybhc" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuUJ" resolve="nodeRef" />
                  <node concept="37vLTw" id="4RAMNF6FUO7" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FUM7" resolve="modelInBundled" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FUMt" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FUO8" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FUO9" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FULs" resolve="projectB" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FUQB" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FUQC" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FULm" resolve="projectA" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FUQD" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FUMj" resolve="nodeInB" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FUMz" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FUOd" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FUOe" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FULm" resolve="projectA" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FUQE" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FUQF" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FULs" resolve="projectB" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FUQG" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FUMe" resolve="nodeInA" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FUMD" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FUOi" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FUOj" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FULm" resolve="projectA" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FUQH" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FUQI" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FULm" resolve="projectA" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FUQJ" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FUMo" resolve="nodeInBundled" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FUMJ" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FUOn" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FUOo" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FULs" resolve="projectB" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FUQK" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FUQL" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FULs" resolve="projectB" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FUQM" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FUMo" resolve="nodeInBundled" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FUMP" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FUOs" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertNull(java.lang.Object)" resolve="assertNull" />
                <node concept="2YIFZM" id="4RAMNF6FUQN" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="10Nm6u" id="4RAMNF6FUQO" role="37wK5m" />
                  <node concept="37vLTw" id="4RAMNF6FUQP" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FUMo" resolve="nodeInBundled" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1LZb2c" id="4RAMNF6FIuv" role="1SL9yI">
      <property role="TrG5h" value="testMissingModelAndNoOpenProjectEdgeCases" />
      <node concept="3cqZAl" id="4RAMNF6FIuw" role="3clF45" />
      <node concept="3clFbS" id="4RAMNF6FXgt" role="3clF47">
        <node concept="3cpWs8" id="4RAMNF6FXe0" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FXdZ" role="3cpWs9">
            <property role="TrG5h" value="fixture" />
            <node concept="3uibUv" id="4RAMNF6FXe1" role="1tU5fm">
              <ref role="3uigEE" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
            </node>
            <node concept="2ShNRf" id="4RAMNF6FXgA" role="33vP2m">
              <node concept="1pGfFk" id="4RAMNF6FXgP" role="2ShVmc">
                <ref role="37wK5l" to="i7mp:4RAMNF6FuOh" resolve="NodeAccessTestFixture" />
                <node concept="2OqwBi" id="4RAMNF6FXlS" role="37wK5m">
                  <node concept="2YIFZM" id="4RAMNF6FXjm" role="2Oq$k0">
                    <ref role="1Pybhc" to="3a50:~MPSCoreComponents" resolve="MPSCoreComponents" />
                    <ref role="37wK5l" to="3a50:~MPSCoreComponents.getInstance()" resolve="getInstance" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FXlT" role="2OqNvi">
                    <ref role="37wK5l" to="3a50:~MPSCoreComponents.getPlatform()" resolve="getPlatform" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3J1_TO" id="4RAMNF6FXgr" role="3cqZAp">
          <node concept="1wplmZ" id="4RAMNF6FXgs" role="1zxBo6">
            <node concept="3clFbS" id="4RAMNF6FXgo" role="1wplMD">
              <node concept="3clFbF" id="4RAMNF6FXgp" role="3cqZAp">
                <node concept="2OqwBi" id="4RAMNF6FXjx" role="3clFbG">
                  <node concept="37vLTw" id="4RAMNF6FXgS" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FXdZ" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FXjy" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuUU" resolve="close" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="4RAMNF6FXe6" role="1zxBo7">
            <node concept="3cpWs8" id="4RAMNF6FXe8" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXe7" role="3cpWs9">
                <property role="TrG5h" value="projectA" />
                <node concept="3uibUv" id="4RAMNF6FXe9" role="1tU5fm">
                  <ref role="3uigEE" to="i7mp:4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FXjH" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FXgU" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FXdZ" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FXjI" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuOT" resolve="createProject" />
                    <node concept="Xl_RD" id="4RAMNF6FXjJ" role="37wK5m">
                      <property role="Xl_RC" value="projectA" />
                    </node>
                    <node concept="3clFbT" id="4RAMNF6FXjK" role="37wK5m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXee" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXed" role="3cpWs9">
                <property role="TrG5h" value="projectB" />
                <node concept="3uibUv" id="4RAMNF6FXef" role="1tU5fm">
                  <ref role="3uigEE" to="i7mp:4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FXjV" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FXgY" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FXdZ" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FXjW" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuOT" resolve="createProject" />
                    <node concept="Xl_RD" id="4RAMNF6FXjX" role="37wK5m">
                      <property role="Xl_RC" value="projectB" />
                    </node>
                    <node concept="3clFbT" id="4RAMNF6FXjY" role="37wK5m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXek" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXej" role="3cpWs9">
                <property role="TrG5h" value="closedProject" />
                <node concept="3uibUv" id="4RAMNF6FXel" role="1tU5fm">
                  <ref role="3uigEE" to="i7mp:4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FXk9" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FXh2" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FXdZ" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FXka" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuOT" resolve="createProject" />
                    <node concept="Xl_RD" id="4RAMNF6FXkb" role="37wK5m">
                      <property role="Xl_RC" value="closedProject" />
                    </node>
                    <node concept="3clFbT" id="4RAMNF6FXkc" role="37wK5m" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXeq" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXep" role="3cpWs9">
                <property role="TrG5h" value="moduleB" />
                <node concept="3uibUv" id="4RAMNF6FXer" role="1tU5fm">
                  <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FXkn" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FXh6" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FXdZ" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FXko" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuPl" resolve="createProjectSolution" />
                    <node concept="37vLTw" id="4RAMNF6FXkp" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FXed" resolve="projectB" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FXkq" role="37wK5m">
                      <property role="Xl_RC" value="moduleB" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXew" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXev" role="3cpWs9">
                <property role="TrG5h" value="closedModule" />
                <node concept="3uibUv" id="4RAMNF6FXex" role="1tU5fm">
                  <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FXk_" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FXha" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FXdZ" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FXkA" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuPl" resolve="createProjectSolution" />
                    <node concept="37vLTw" id="4RAMNF6FXkB" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FXej" resolve="closedProject" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FXkC" role="37wK5m">
                      <property role="Xl_RC" value="closedModule" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXeA" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXe_" role="3cpWs9">
                <property role="TrG5h" value="modelB" />
                <node concept="3uibUv" id="4RAMNF6FXeB" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FXkN" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FXhe" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FXdZ" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FXkO" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuU7" resolve="registerModel" />
                    <node concept="37vLTw" id="4RAMNF6FXkP" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FXep" resolve="moduleB" />
                    </node>
                    <node concept="2YIFZM" id="4RAMNF6FXlU" role="37wK5m">
                      <ref role="1Pybhc" to="w1kc:~SModelId" resolve="SModelId" />
                      <ref role="37wK5l" to="w1kc:~SModelId.generate()" resolve="generate" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FXkR" role="37wK5m">
                      <property role="Xl_RC" value="modelB" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXeH" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXeG" role="3cpWs9">
                <property role="TrG5h" value="closedModel" />
                <node concept="3uibUv" id="4RAMNF6FXeI" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6FXl2" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FXhj" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FXdZ" resolve="fixture" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6FXl3" role="2OqNvi">
                    <ref role="37wK5l" to="i7mp:4RAMNF6FuU7" resolve="registerModel" />
                    <node concept="37vLTw" id="4RAMNF6FXl4" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FXev" resolve="closedModule" />
                    </node>
                    <node concept="2YIFZM" id="4RAMNF6FXlV" role="37wK5m">
                      <ref role="1Pybhc" to="w1kc:~SModelId" resolve="SModelId" />
                      <ref role="37wK5l" to="w1kc:~SModelId.generate()" resolve="generate" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FXl6" role="37wK5m">
                      <property role="Xl_RC" value="closedModel" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXeO" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXeN" role="3cpWs9">
                <property role="TrG5h" value="missingModel" />
                <node concept="3uibUv" id="4RAMNF6FXeP" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                </node>
                <node concept="2ShNRf" id="4RAMNF6FXho" role="33vP2m">
                  <node concept="1pGfFk" id="4RAMNF6FXhU" role="2ShVmc">
                    <ref role="37wK5l" to="w1kc:~SModelReference.&lt;init&gt;(org.jetbrains.mps.openapi.module.SModuleReference,org.jetbrains.mps.openapi.model.SModelId,java.lang.String)" resolve="SModelReference" />
                    <node concept="10Nm6u" id="4RAMNF6FXhV" role="37wK5m" />
                    <node concept="2YIFZM" id="4RAMNF6FXl7" role="37wK5m">
                      <ref role="1Pybhc" to="w1kc:~SModelId" resolve="SModelId" />
                      <ref role="37wK5l" to="w1kc:~SModelId.generate()" resolve="generate" />
                    </node>
                    <node concept="Xl_RD" id="4RAMNF6FXhX" role="37wK5m">
                      <property role="Xl_RC" value="missing.model" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXeV" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXeU" role="3cpWs9">
                <property role="TrG5h" value="nodeInB" />
                <node concept="3uibUv" id="4RAMNF6FXeW" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FXhY" role="33vP2m">
                  <ref role="1Pybhc" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuUJ" resolve="nodeRef" />
                  <node concept="37vLTw" id="4RAMNF6FXhZ" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXe_" resolve="modelB" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXf0" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXeZ" role="3cpWs9">
                <property role="TrG5h" value="nodeInClosed" />
                <node concept="3uibUv" id="4RAMNF6FXf1" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FXi0" role="33vP2m">
                  <ref role="1Pybhc" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuUJ" resolve="nodeRef" />
                  <node concept="37vLTw" id="4RAMNF6FXi1" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXeG" resolve="closedModel" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXf5" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXf4" role="3cpWs9">
                <property role="TrG5h" value="missingNodeRef" />
                <node concept="3uibUv" id="4RAMNF6FXf6" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FXi2" role="33vP2m">
                  <ref role="1Pybhc" to="i7mp:4RAMNF6FuMf" resolve="NodeAccessTestFixture" />
                  <ref role="37wK5l" to="i7mp:4RAMNF6FuUJ" resolve="nodeRef" />
                  <node concept="37vLTw" id="4RAMNF6FXi3" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXeN" resolve="missingModel" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXfa" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXf9" role="3cpWs9">
                <property role="TrG5h" value="nullModelNodeRef" />
                <node concept="3uibUv" id="4RAMNF6FXfb" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                </node>
                <node concept="2ShNRf" id="4RAMNF6FXi4" role="33vP2m">
                  <node concept="1pGfFk" id="4RAMNF6FXii" role="2ShVmc">
                    <ref role="37wK5l" to="w1kc:~SNodePointer.&lt;init&gt;(org.jetbrains.mps.openapi.model.SModelReference,org.jetbrains.mps.openapi.model.SNodeId)" resolve="SNodePointer" />
                    <node concept="10QFUN" id="4RAMNF6FXij" role="37wK5m">
                      <node concept="10Nm6u" id="4RAMNF6FXik" role="10QFUP" />
                      <node concept="3uibUv" id="4RAMNF6FXil" role="10QFUM">
                        <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
                      </node>
                    </node>
                    <node concept="10Nm6u" id="4RAMNF6FXim" role="37wK5m" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FXfh" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FXin" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FXio" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FXe7" resolve="projectA" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FXl8" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FXl9" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXe7" resolve="projectA" />
                  </node>
                  <node concept="10Nm6u" id="4RAMNF6FXla" role="37wK5m" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FXfn" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FXis" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertNull(java.lang.Object)" resolve="assertNull" />
                <node concept="2YIFZM" id="4RAMNF6FXlb" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="10Nm6u" id="4RAMNF6FXlc" role="37wK5m" />
                  <node concept="10Nm6u" id="4RAMNF6FXld" role="37wK5m" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FXfs" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FXiw" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FXix" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FXe7" resolve="projectA" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FXle" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FXlf" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXe7" resolve="projectA" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FXlg" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXf9" resolve="nullModelNodeRef" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FXfy" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FXi_" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertNull(java.lang.Object)" resolve="assertNull" />
                <node concept="2YIFZM" id="4RAMNF6FXlh" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="10Nm6u" id="4RAMNF6FXli" role="37wK5m" />
                  <node concept="37vLTw" id="4RAMNF6FXlj" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXf9" resolve="nullModelNodeRef" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FXfB" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FXiD" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FXiE" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FXe7" resolve="projectA" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FXlk" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FXll" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXe7" resolve="projectA" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FXlm" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXf4" resolve="missingNodeRef" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FXfH" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FXiI" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertNull(java.lang.Object)" resolve="assertNull" />
                <node concept="2YIFZM" id="4RAMNF6FXln" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="10Nm6u" id="4RAMNF6FXlo" role="37wK5m" />
                  <node concept="37vLTw" id="4RAMNF6FXlp" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXf4" resolve="missingNodeRef" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FXfM" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FXiM" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FXiN" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FXe7" resolve="projectA" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FXlq" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FXlr" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXe7" resolve="projectA" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FXls" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXeZ" resolve="nodeInClosed" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FXfS" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FXiR" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertNull(java.lang.Object)" resolve="assertNull" />
                <node concept="2YIFZM" id="4RAMNF6FXlt" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:2Sv4ObXJ51E" resolve="getProjectForNode" />
                  <node concept="10Nm6u" id="4RAMNF6FXlu" role="37wK5m" />
                  <node concept="37vLTw" id="4RAMNF6FXlv" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXeZ" resolve="nodeInClosed" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="4RAMNF6FXfY" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FXfX" role="3cpWs9">
                <property role="TrG5h" value="noOpenProjects" />
                <node concept="3uibUv" id="4RAMNF6FXfZ" role="1tU5fm">
                  <ref role="3uigEE" to="33ny:~List" resolve="List" />
                  <node concept="3uibUv" id="4RAMNF6FXg0" role="11_B2D">
                    <ref role="3uigEE" to="z1c3:~Project" resolve="Project" />
                  </node>
                </node>
                <node concept="2YIFZM" id="4RAMNF6FXiV" role="33vP2m">
                  <ref role="1Pybhc" to="33ny:~Collections" resolve="Collections" />
                  <ref role="37wK5l" to="33ny:~Collections.emptyList()" resolve="emptyList" />
                  <node concept="3uibUv" id="4RAMNF6FXiW" role="3PaCim">
                    <ref role="3uigEE" to="z1c3:~Project" resolve="Project" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FXg3" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FXiX" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertNull(java.lang.Object)" resolve="assertNull" />
                <node concept="2YIFZM" id="4RAMNF6FXlw" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:4RAMNF6EsXM" resolve="getProjectForNode" />
                  <node concept="10Nm6u" id="4RAMNF6FXlx" role="37wK5m" />
                  <node concept="37vLTw" id="4RAMNF6FXly" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXeU" resolve="nodeInB" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FXlz" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXfX" resolve="noOpenProjects" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FXg9" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FXj2" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FXj3" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FXe7" resolve="projectA" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FXl$" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:4RAMNF6EsXM" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FXl_" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXe7" resolve="projectA" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FXlA" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXeU" resolve="nodeInB" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FXlB" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXfX" resolve="noOpenProjects" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="4RAMNF6FXgg" role="3cqZAp">
              <node concept="2YIFZM" id="4RAMNF6FXj8" role="3clFbG">
                <ref role="1Pybhc" to="rjhg:~Assert" resolve="Assert" />
                <ref role="37wK5l" to="rjhg:~Assert.assertSame(java.lang.Object,java.lang.Object)" resolve="assertSame" />
                <node concept="37vLTw" id="4RAMNF6FXj9" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FXed" resolve="projectB" />
                </node>
                <node concept="2YIFZM" id="4RAMNF6FXlC" role="37wK5m">
                  <ref role="1Pybhc" to="8bn5:2lt1tUBuCdK" resolve="HandlerUtil" />
                  <ref role="37wK5l" to="8bn5:4RAMNF6EsXM" resolve="getProjectForNode" />
                  <node concept="37vLTw" id="4RAMNF6FXlD" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXed" resolve="projectB" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FXlE" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXeU" resolve="nodeInB" />
                  </node>
                  <node concept="37vLTw" id="4RAMNF6FXlF" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FXfX" resolve="noOpenProjects" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
</model>

