<?xml version="1.0" encoding="UTF-8"?>
<model ref="r:39e596a9-ed2d-4e2f-b055-9544a1f3a151(jetbrains.mps.tool.builder.converter)">
  <persistence version="9" />
  <languages>
    <use id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage" version="12" />
    <use id="c7fb639f-be78-4307-89b0-b5959c3fa8c8" name="jetbrains.mps.lang.text" version="0" />
    <use id="f2801650-65d5-424e-bb1b-463a8781b786" name="jetbrains.mps.baseLanguage.javadoc" version="3" />
  </languages>
  <imports>
    <import index="guwi" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.io(JDK/)" />
    <import index="33ny" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util(JDK/)" />
    <import index="wyt6" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.lang(JDK/)" />
    <import index="fyhk" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps(MPS.Core/)" />
    <import index="ends" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.extapi.persistence(MPS.Core/)" />
    <import index="pa15" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.persistence(MPS.Core/)" />
    <import index="dush" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.persistence(MPS.OpenAPI/)" />
    <import index="18ew" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.util(MPS.Core/)" />
    <import index="mhbf" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.model(MPS.OpenAPI/)" />
    <import index="z1c3" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.project(MPS.Core/)" />
    <import index="4o98" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.core.platform(MPS.Core/)" />
    <import index="mhfm" ref="3f233e7f-b8a6-46d2-a57f-795d56775243/java:org.jetbrains.annotations(Annotations/)" />
    <import index="1ctc" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util.stream(JDK/)" />
    <import index="3ju5" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.vfs(MPS.Core/)" />
    <import index="wyuk" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.components(MPS.Core/)" />
  </imports>
  <registry>
    <language id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage">
      <concept id="1082485599095" name="jetbrains.mps.baseLanguage.structure.BlockStatement" flags="nn" index="9aQIb">
        <child id="1082485599096" name="statements" index="9aQI4" />
      </concept>
      <concept id="1215693861676" name="jetbrains.mps.baseLanguage.structure.BaseAssignmentExpression" flags="nn" index="d038R">
        <child id="1068498886297" name="rValue" index="37vLTx" />
        <child id="1068498886295" name="lValue" index="37vLTJ" />
      </concept>
      <concept id="1202948039474" name="jetbrains.mps.baseLanguage.structure.InstanceMethodCallOperation" flags="nn" index="liA8E" />
      <concept id="8118189177080264853" name="jetbrains.mps.baseLanguage.structure.AlternativeType" flags="ig" index="nSUau">
        <child id="8118189177080264854" name="alternative" index="nSUat" />
      </concept>
      <concept id="1465982738277781862" name="jetbrains.mps.baseLanguage.structure.PlaceholderMember" flags="nn" index="2tJIrI" />
      <concept id="1154032098014" name="jetbrains.mps.baseLanguage.structure.AbstractLoopStatement" flags="nn" index="2LF5Ji">
        <child id="1154032183016" name="body" index="2LFqv$" />
      </concept>
      <concept id="1197027756228" name="jetbrains.mps.baseLanguage.structure.DotExpression" flags="nn" index="2OqwBi">
        <child id="1197027771414" name="operand" index="2Oq$k0" />
        <child id="1197027833540" name="operation" index="2OqNvi" />
      </concept>
      <concept id="1083260308424" name="jetbrains.mps.baseLanguage.structure.EnumConstantReference" flags="nn" index="Rm8GO">
        <reference id="1083260308426" name="enumConstantDeclaration" index="Rm8GQ" />
        <reference id="1144432896254" name="enumClass" index="1Px2BO" />
      </concept>
      <concept id="1145552977093" name="jetbrains.mps.baseLanguage.structure.GenericNewExpression" flags="nn" index="2ShNRf">
        <child id="1145553007750" name="creator" index="2ShVmc" />
      </concept>
      <concept id="1070475926800" name="jetbrains.mps.baseLanguage.structure.StringLiteral" flags="nn" index="Xl_RD">
        <property id="1070475926801" name="value" index="Xl_RC" />
      </concept>
      <concept id="4952749571008284462" name="jetbrains.mps.baseLanguage.structure.CatchVariable" flags="ng" index="XOnhg" />
      <concept id="1081236700938" name="jetbrains.mps.baseLanguage.structure.StaticMethodDeclaration" flags="ig" index="2YIFZL" />
      <concept id="1081236700937" name="jetbrains.mps.baseLanguage.structure.StaticMethodCall" flags="nn" index="2YIFZM">
        <reference id="1144433194310" name="classConcept" index="1Pybhc" />
      </concept>
      <concept id="1164991038168" name="jetbrains.mps.baseLanguage.structure.ThrowStatement" flags="nn" index="YS8fn">
        <child id="1164991057263" name="throwable" index="YScLw" />
      </concept>
      <concept id="1070533707846" name="jetbrains.mps.baseLanguage.structure.StaticFieldReference" flags="nn" index="10M0yZ">
        <reference id="1144433057691" name="classifier" index="1PxDUh" />
      </concept>
      <concept id="1070534058343" name="jetbrains.mps.baseLanguage.structure.NullLiteral" flags="nn" index="10Nm6u" />
      <concept id="1068390468200" name="jetbrains.mps.baseLanguage.structure.FieldDeclaration" flags="ig" index="312cEg" />
      <concept id="1068390468198" name="jetbrains.mps.baseLanguage.structure.ClassConcept" flags="ig" index="312cEu">
        <property id="1075300953594" name="abstractClass" index="1sVAO0" />
        <property id="1221565133444" name="isFinal" index="1EXbeo" />
      </concept>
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
        <property id="4276006055363816570" name="isSynchronized" index="od$2w" />
        <property id="1181808852946" name="isFinal" index="DiZV1" />
        <child id="1068580123133" name="returnType" index="3clF45" />
        <child id="1068580123134" name="parameter" index="3clF46" />
        <child id="1068580123135" name="body" index="3clF47" />
      </concept>
      <concept id="1068580123165" name="jetbrains.mps.baseLanguage.structure.InstanceMethodDeclaration" flags="ig" index="3clFb_" />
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
      <concept id="1068580123140" name="jetbrains.mps.baseLanguage.structure.ConstructorDeclaration" flags="ig" index="3clFbW" />
      <concept id="1068580320020" name="jetbrains.mps.baseLanguage.structure.IntegerConstant" flags="nn" index="3cmrfG">
        <property id="1068580320021" name="value" index="3cmrfH" />
      </concept>
      <concept id="1068581242878" name="jetbrains.mps.baseLanguage.structure.ReturnStatement" flags="nn" index="3cpWs6">
        <child id="1068581517676" name="expression" index="3cqZAk" />
      </concept>
      <concept id="1068581242864" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclarationStatement" flags="nn" index="3cpWs8">
        <child id="1068581242865" name="localVariableDeclaration" index="3cpWs9" />
      </concept>
      <concept id="1068581242863" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclaration" flags="nr" index="3cpWsn" />
      <concept id="1068581517677" name="jetbrains.mps.baseLanguage.structure.VoidType" flags="in" index="3cqZAl" />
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
      <concept id="3093926081414150598" name="jetbrains.mps.baseLanguage.structure.MultipleCatchClause" flags="ng" index="3uVAMA">
        <child id="8276990574895933173" name="catchBody" index="1zc67A" />
        <child id="8276990574895933172" name="throwable" index="1zc67B" />
      </concept>
      <concept id="8276990574909231788" name="jetbrains.mps.baseLanguage.structure.FinallyClause" flags="ng" index="1wplmZ">
        <child id="8276990574909234106" name="finallyBody" index="1wplMD" />
      </concept>
      <concept id="1073239437375" name="jetbrains.mps.baseLanguage.structure.NotEqualsExpression" flags="nn" index="3y3z36" />
      <concept id="1184950988562" name="jetbrains.mps.baseLanguage.structure.ArrayCreator" flags="nn" index="3$_iS1">
        <child id="1184951007469" name="componentType" index="3$_nBY" />
        <child id="1184952969026" name="dimensionExpression" index="3$GQph" />
      </concept>
      <concept id="1184952934362" name="jetbrains.mps.baseLanguage.structure.DimensionExpression" flags="nn" index="3$GHV9">
        <child id="1184953288404" name="expression" index="3$I4v7" />
      </concept>
      <concept id="1178549954367" name="jetbrains.mps.baseLanguage.structure.IVisible" flags="ngI" index="1B3ioH">
        <child id="1178549979242" name="visibility" index="1B3o_S" />
      </concept>
      <concept id="1144226303539" name="jetbrains.mps.baseLanguage.structure.ForeachStatement" flags="nn" index="1DcWWT">
        <child id="1144226360166" name="iterable" index="1DdaDG" />
      </concept>
      <concept id="1144230876926" name="jetbrains.mps.baseLanguage.structure.AbstractForStatement" flags="nn" index="1DupvO">
        <child id="1144230900587" name="variable" index="1Duv9x" />
      </concept>
      <concept id="5351203823916750322" name="jetbrains.mps.baseLanguage.structure.TryUniversalStatement" flags="nn" index="3J1_TO">
        <child id="8276990574886367510" name="catchClause" index="1zxBo5" />
        <child id="8276990574886367509" name="finallyClause" index="1zxBo6" />
        <child id="8276990574886367508" name="body" index="1zxBo7" />
      </concept>
      <concept id="6329021646629104954" name="jetbrains.mps.baseLanguage.structure.SingleLineComment" flags="nn" index="3SKdUt">
        <child id="8356039341262087992" name="line" index="1aUNEU" />
      </concept>
      <concept id="1146644602865" name="jetbrains.mps.baseLanguage.structure.PublicVisibility" flags="nn" index="3Tm1VV" />
      <concept id="1146644623116" name="jetbrains.mps.baseLanguage.structure.PrivateVisibility" flags="nn" index="3Tm6S6" />
      <concept id="1116615150612" name="jetbrains.mps.baseLanguage.structure.ClassifierClassExpression" flags="nn" index="3VsKOn">
        <reference id="1116615189566" name="classifier" index="3VsUkX" />
      </concept>
    </language>
    <language id="f2801650-65d5-424e-bb1b-463a8781b786" name="jetbrains.mps.baseLanguage.javadoc">
      <concept id="5858074156537516430" name="jetbrains.mps.baseLanguage.javadoc.structure.ReturnBlockDocTag" flags="ng" index="x79VA" />
      <concept id="6971016359099800069" name="jetbrains.mps.baseLanguage.javadoc.structure.IHoldSingleCommentLine" flags="ngI" index="2JaDLO">
        <child id="6971016359099801474" name="commentBody" index="2JaDBN" />
      </concept>
      <concept id="5349172909345501395" name="jetbrains.mps.baseLanguage.javadoc.structure.BaseDocComment" flags="ng" index="P$AiS">
        <child id="5383422241790532083" name="tags" index="3nqlJM" />
      </concept>
      <concept id="5349172909345532724" name="jetbrains.mps.baseLanguage.javadoc.structure.MethodDocComment" flags="ng" index="P$JXv" />
      <concept id="5085607816302529296" name="jetbrains.mps.baseLanguage.javadoc.structure.IHoldCommentLines" flags="ngI" index="1VezTd">
        <child id="5085607816302529587" name="commentBody" index="1Vez_I" />
      </concept>
      <concept id="5085607816306582224" name="jetbrains.mps.baseLanguage.javadoc.structure.InlineTagCommentTextElement" flags="ng" index="1Vtdud">
        <child id="5085607816306582225" name="tag" index="1Vtduc" />
      </concept>
      <concept id="5085607816306633585" name="jetbrains.mps.baseLanguage.javadoc.structure.CodeInlineDocTagTE" flags="ng" index="1VuTSG" />
    </language>
    <language id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core">
      <concept id="1133920641626" name="jetbrains.mps.lang.core.structure.BaseConcept" flags="ng" index="2VYdi">
        <child id="5169995583184591170" name="smodelAttribute" index="lGtFl" />
      </concept>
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
  <node concept="312cEu" id="6NgXkpAWLJ0">
    <property role="TrG5h" value="ConvertToBinaryWorker" />
    <property role="1sVAO0" value="false" />
    <property role="1EXbeo" value="true" />
    <node concept="3Tm1VV" id="6NgXkpAWLJ2" role="1B3o_S" />
    <node concept="312cEg" id="1XAHtgEFbzY" role="jymVt">
      <property role="TrG5h" value="myMap" />
      <property role="3TUv4t" value="true" />
      <node concept="3Tm6S6" id="1XAHtgEFbzZ" role="1B3o_S" />
      <node concept="3uibUv" id="1XAHtgEFb$1" role="1tU5fm">
        <ref role="3uigEE" to="33ny:~Map" resolve="Map" />
        <node concept="3uibUv" id="1XAHtgEIeKK" role="11_B2D">
          <ref role="3uigEE" to="guwi:~File" resolve="File" />
        </node>
        <node concept="3uibUv" id="1XAHtgEIfxV" role="11_B2D">
          <ref role="3uigEE" to="guwi:~File" resolve="File" />
        </node>
      </node>
    </node>
    <node concept="312cEg" id="1XAHtgEFbZy" role="jymVt">
      <property role="TrG5h" value="myStripImplementation" />
      <property role="3TUv4t" value="true" />
      <node concept="3Tm6S6" id="1XAHtgEFbZz" role="1B3o_S" />
      <node concept="3uibUv" id="1XAHtgEFbZ_" role="1tU5fm">
        <ref role="3uigEE" to="wyt6:~Boolean" resolve="Boolean" />
      </node>
    </node>
    <node concept="2tJIrI" id="1XAHtgEI_LG" role="jymVt" />
    <node concept="2tJIrI" id="1XAHtgEFjiZ" role="jymVt" />
    <node concept="3clFbW" id="6NgXkpAWLJ3" role="jymVt">
      <property role="od$2w" value="false" />
      <property role="DiZV1" value="false" />
      <node concept="3cqZAl" id="6NgXkpAWLJ4" role="3clF45" />
      <node concept="3clFbS" id="6NgXkpAWLJ5" role="3clF47">
        <node concept="3clFbF" id="1XAHtgEFb$4" role="3cqZAp">
          <node concept="37vLTI" id="1XAHtgEFb$6" role="3clFbG">
            <node concept="37vLTw" id="1XAHtgEFb$9" role="37vLTJ">
              <ref role="3cqZAo" node="1XAHtgEFbzY" resolve="myMap" />
            </node>
            <node concept="37vLTw" id="1XAHtgEFb$a" role="37vLTx">
              <ref role="3cqZAo" node="1XAHtgEFbkb" resolve="map" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="1XAHtgEFbZA" role="3cqZAp">
          <node concept="37vLTI" id="1XAHtgEFbZC" role="3clFbG">
            <node concept="37vLTw" id="1XAHtgEFbZF" role="37vLTJ">
              <ref role="3cqZAo" node="1XAHtgEFbZy" resolve="myStripImplementation" />
            </node>
            <node concept="37vLTw" id="1XAHtgEFbZG" role="37vLTx">
              <ref role="3cqZAo" node="1XAHtgEFbkf" resolve="stripImplementation" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="6NgXkpAWLJ6" role="1B3o_S" />
      <node concept="37vLTG" id="1XAHtgEFbkb" role="3clF46">
        <property role="TrG5h" value="map" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="1XAHtgEFbkc" role="1tU5fm">
          <ref role="3uigEE" to="33ny:~Map" resolve="Map" />
          <node concept="3uibUv" id="1XAHtgEIepk" role="11_B2D">
            <ref role="3uigEE" to="guwi:~File" resolve="File" />
          </node>
          <node concept="3uibUv" id="1XAHtgEIe_d" role="11_B2D">
            <ref role="3uigEE" to="guwi:~File" resolve="File" />
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="1XAHtgEFbkf" role="3clF46">
        <property role="TrG5h" value="stripImplementation" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="1XAHtgEFbkg" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~Boolean" resolve="Boolean" />
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="2Jqa$lyRxFr" role="jymVt" />
    <node concept="3clFb_" id="6NgXkpAWLJ7" role="jymVt">
      <property role="TrG5h" value="work" />
      <property role="od$2w" value="false" />
      <property role="DiZV1" value="false" />
      <node concept="3clFbS" id="1tEeqpFfPMK" role="3clF47">
        <node concept="3cpWs8" id="1tEeqpFfPMb" role="3cqZAp">
          <node concept="3cpWsn" id="1tEeqpFfPMa" role="3cpWs9">
            <property role="3TUv4t" value="true" />
            <property role="TrG5h" value="platform" />
            <node concept="3uibUv" id="1tEeqpFfPMc" role="1tU5fm">
              <ref role="3uigEE" to="4o98:~Platform" resolve="Platform" />
            </node>
            <node concept="2ShNRf" id="1tEeqpFfPN1" role="33vP2m">
              <node concept="1pGfFk" id="1tEeqpFfPN3" role="2ShVmc">
                <ref role="37wK5l" to="4o98:~PersistenceOnlyPlatform.&lt;init&gt;()" resolve="PersistenceOnlyPlatform" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="1tEeqpFfPMe" role="3cqZAp">
          <node concept="2YIFZM" id="1tEeqpFfPN6" role="3clFbG">
            <ref role="1Pybhc" to="fyhk:~RuntimeFlags" resolve="RuntimeFlags" />
            <ref role="37wK5l" to="fyhk:~RuntimeFlags.setMergeDriverMode(boolean)" resolve="setMergeDriverMode" />
            <node concept="3clFbT" id="1tEeqpFfPN7" role="37wK5m">
              <property role="3clFbU" value="true" />
            </node>
          </node>
        </node>
        <node concept="3J1_TO" id="1tEeqpFfPMI" role="3cqZAp">
          <node concept="1wplmZ" id="1tEeqpFfPMJ" role="1zxBo6">
            <node concept="3clFbS" id="1tEeqpFfPMF" role="1wplMD">
              <node concept="3clFbF" id="1tEeqpFfPMG" role="3cqZAp">
                <node concept="2OqwBi" id="1tEeqpFfPNO" role="3clFbG">
                  <node concept="37vLTw" id="1tEeqpFfPNa" role="2Oq$k0">
                    <ref role="3cqZAo" node="1tEeqpFfPMa" resolve="platform" />
                  </node>
                  <node concept="liA8E" id="1tEeqpFfPNP" role="2OqNvi">
                    <ref role="37wK5l" to="4o98:~Platform.dispose()" resolve="dispose" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="1tEeqpFfPMi" role="1zxBo7">
            <node concept="3cpWs8" id="1tEeqpFfPMk" role="3cqZAp">
              <node concept="3cpWsn" id="1tEeqpFfPMj" role="3cpWs9">
                <property role="TrG5h" value="fs" />
                <node concept="3uibUv" id="1tEeqpFfPMl" role="1tU5fm">
                  <ref role="3uigEE" to="3ju5:~IFileSystem" resolve="IFileSystem" />
                </node>
                <node concept="2OqwBi" id="1tEeqpFfPTM" role="33vP2m">
                  <node concept="2OqwBi" id="1tEeqpFfPO8" role="2Oq$k0">
                    <node concept="37vLTw" id="1tEeqpFfPNm" role="2Oq$k0">
                      <ref role="3cqZAo" node="1tEeqpFfPMa" resolve="platform" />
                    </node>
                    <node concept="liA8E" id="1tEeqpFfPO9" role="2OqNvi">
                      <ref role="37wK5l" to="wyuk:~ComponentHost.findComponent(java.lang.Class)" resolve="findComponent" />
                      <node concept="3VsKOn" id="1tEeqpFfPOa" role="37wK5m">
                        <ref role="3VsUkX" to="3ju5:~VFSManager" resolve="VFSManager" />
                      </node>
                    </node>
                  </node>
                  <node concept="liA8E" id="1tEeqpFfPTN" role="2OqNvi">
                    <ref role="37wK5l" to="3ju5:~VFSManager.getFileSystem(java.lang.String)" resolve="getFileSystem" />
                    <node concept="10M0yZ" id="1tEeqpFfPTO" role="37wK5m">
                      <ref role="1PxDUh" to="3ju5:~VFSManager" resolve="VFSManager" />
                      <ref role="3cqZAo" to="3ju5:~VFSManager.FILE_FS" resolve="FILE_FS" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="1DcWWT" id="1tEeqpFfPMr" role="3cqZAp">
              <node concept="2OqwBi" id="1tEeqpFfPS2" role="1DdaDG">
                <node concept="37vLTw" id="1tEeqpFfPNu" role="2Oq$k0">
                  <ref role="3cqZAo" node="1XAHtgEFbzY" resolve="myMap" />
                </node>
                <node concept="liA8E" id="1tEeqpFfPS3" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~Map.entrySet()" resolve="entrySet" />
                </node>
              </node>
              <node concept="3cpWsn" id="1tEeqpFfPM$" role="1Duv9x">
                <property role="TrG5h" value="entry" />
                <node concept="3uibUv" id="1tEeqpFfPMA" role="1tU5fm">
                  <ref role="3uigEE" to="33ny:~Map$Entry" resolve="Map.Entry" />
                  <node concept="3uibUv" id="1tEeqpFfPMB" role="11_B2D">
                    <ref role="3uigEE" to="guwi:~File" resolve="File" />
                  </node>
                  <node concept="3uibUv" id="1tEeqpFfPMC" role="11_B2D">
                    <ref role="3uigEE" to="guwi:~File" resolve="File" />
                  </node>
                </node>
              </node>
              <node concept="3clFbS" id="1tEeqpFfPMt" role="2LFqv$">
                <node concept="3clFbF" id="1tEeqpFfPMu" role="3cqZAp">
                  <node concept="1rXfSq" id="1tEeqpFfPMv" role="3clFbG">
                    <ref role="37wK5l" node="1tEeqpFg8He" resolve="convertModelToBinary" />
                    <node concept="2OqwBi" id="1tEeqpFfPSB" role="37wK5m">
                      <node concept="37vLTw" id="1tEeqpFfPNy" role="2Oq$k0">
                        <ref role="3cqZAo" node="1tEeqpFfPMj" resolve="fs" />
                      </node>
                      <node concept="liA8E" id="1tEeqpFfPSC" role="2OqNvi">
                        <ref role="37wK5l" to="3ju5:~IFileSystem.getFile(java.io.File)" resolve="getFile" />
                        <node concept="2OqwBi" id="1tEeqpFfPUS" role="37wK5m">
                          <node concept="37vLTw" id="1tEeqpFfPTS" role="2Oq$k0">
                            <ref role="3cqZAo" node="1tEeqpFfPM$" resolve="entry" />
                          </node>
                          <node concept="liA8E" id="1tEeqpFfPUT" role="2OqNvi">
                            <ref role="37wK5l" to="33ny:~Map$Entry.getKey()" resolve="getKey" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="2OqwBi" id="1tEeqpFfPSO" role="37wK5m">
                      <node concept="37vLTw" id="1tEeqpFfPNB" role="2Oq$k0">
                        <ref role="3cqZAo" node="1tEeqpFfPMj" resolve="fs" />
                      </node>
                      <node concept="liA8E" id="1tEeqpFfPSP" role="2OqNvi">
                        <ref role="37wK5l" to="3ju5:~IFileSystem.getFile(java.io.File)" resolve="getFile" />
                        <node concept="2OqwBi" id="1tEeqpFfPVO" role="37wK5m">
                          <node concept="37vLTw" id="1tEeqpFfPTW" role="2Oq$k0">
                            <ref role="3cqZAo" node="1tEeqpFfPM$" resolve="entry" />
                          </node>
                          <node concept="liA8E" id="1tEeqpFfPVP" role="2OqNvi">
                            <ref role="37wK5l" to="33ny:~Map$Entry.getValue()" resolve="getValue" />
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
      <node concept="3Tm1VV" id="6NgXkpAWLJD" role="1B3o_S" />
      <node concept="3cqZAl" id="6NgXkpAWLJE" role="3clF45" />
    </node>
    <node concept="2tJIrI" id="2Jqa$lyRxu8" role="jymVt" />
    <node concept="3clFb_" id="1tEeqpFg8He" role="jymVt">
      <property role="TrG5h" value="convertModelToBinary" />
      <node concept="37vLTG" id="1tEeqpFg8Hf" role="3clF46">
        <property role="TrG5h" value="sourceFile" />
        <node concept="3uibUv" id="1tEeqpFg8Hg" role="1tU5fm">
          <ref role="3uigEE" to="3ju5:~IFile" resolve="IFile" />
        </node>
      </node>
      <node concept="37vLTG" id="1tEeqpFg8Hh" role="3clF46">
        <property role="TrG5h" value="destFile" />
        <node concept="3uibUv" id="1tEeqpFg8Hi" role="1tU5fm">
          <ref role="3uigEE" to="3ju5:~IFile" resolve="IFile" />
        </node>
      </node>
      <node concept="3clFbS" id="1tEeqpFg8Hj" role="3clF47">
        <node concept="3cpWs8" id="1tEeqpFg8Hl" role="3cqZAp">
          <node concept="3cpWsn" id="1tEeqpFg8Hk" role="3cpWs9">
            <property role="3TUv4t" value="true" />
            <property role="TrG5h" value="pf" />
            <node concept="3uibUv" id="1tEeqpFg8Hm" role="1tU5fm">
              <ref role="3uigEE" to="dush:~PersistenceFacade" resolve="PersistenceFacade" />
            </node>
            <node concept="2YIFZM" id="1tEeqpFg8Ka" role="33vP2m">
              <ref role="1Pybhc" to="dush:~PersistenceFacade" resolve="PersistenceFacade" />
              <ref role="37wK5l" to="dush:~PersistenceFacade.getInstance()" resolve="getInstance" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="1tEeqpFg8Hp" role="3cqZAp">
          <node concept="3cpWsn" id="1tEeqpFg8Ho" role="3cpWs9">
            <property role="TrG5h" value="modelFactory" />
            <node concept="3uibUv" id="1tEeqpFg8Hq" role="1tU5fm">
              <ref role="3uigEE" to="dush:~ModelFactory" resolve="ModelFactory" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="1tEeqpFg8Hs" role="3cqZAp">
          <node concept="3cpWsn" id="1tEeqpFg8Hr" role="3cpWs9">
            <property role="TrG5h" value="source" />
            <node concept="3uibUv" id="1tEeqpFg8Ht" role="1tU5fm">
              <ref role="3uigEE" to="dush:~DataSource" resolve="DataSource" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="1tEeqpFg8Hv" role="3cqZAp">
          <node concept="3cpWsn" id="1tEeqpFg8Hu" role="3cpWs9">
            <property role="TrG5h" value="perRootModelFolder" />
            <node concept="3uibUv" id="1tEeqpFg8Hw" role="1tU5fm">
              <ref role="3uigEE" to="3ju5:~IFile" resolve="IFile" />
            </node>
            <node concept="1rXfSq" id="1tEeqpFg8Hx" role="33vP2m">
              <ref role="37wK5l" node="1tEeqpFgfxk" resolve="getPerRootModelFolder" />
              <node concept="37vLTw" id="1tEeqpFg8Hy" role="37wK5m">
                <ref role="3cqZAo" node="1tEeqpFg8Hf" resolve="sourceFile" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="1tEeqpFg8Hz" role="3cqZAp">
          <node concept="3y3z36" id="1tEeqpFg8H$" role="3clFbw">
            <node concept="37vLTw" id="1tEeqpFg8H_" role="3uHU7B">
              <ref role="3cqZAo" node="1tEeqpFg8Hu" resolve="perRootModelFolder" />
            </node>
            <node concept="10Nm6u" id="1tEeqpFg8HA" role="3uHU7w" />
          </node>
          <node concept="9aQIb" id="1tEeqpFg8HN" role="9aQIa">
            <node concept="3clFbS" id="1tEeqpFg8HO" role="9aQI4">
              <node concept="3clFbF" id="1tEeqpFg8HP" role="3cqZAp">
                <node concept="37vLTI" id="1tEeqpFg8HQ" role="3clFbG">
                  <node concept="37vLTw" id="1tEeqpFg8HR" role="37vLTJ">
                    <ref role="3cqZAo" node="1tEeqpFg8Ho" resolve="modelFactory" />
                  </node>
                  <node concept="2OqwBi" id="1tEeqpFg8Ny" role="37vLTx">
                    <node concept="37vLTw" id="1tEeqpFg8Kd" role="2Oq$k0">
                      <ref role="3cqZAo" node="1tEeqpFg8Hk" resolve="pf" />
                    </node>
                    <node concept="liA8E" id="1tEeqpFg8Nz" role="2OqNvi">
                      <ref role="37wK5l" to="dush:~PersistenceFacade.getModelFactory(java.lang.String)" resolve="getModelFactory" />
                      <node concept="2YIFZM" id="1tEeqpFg8TY" role="37wK5m">
                        <ref role="1Pybhc" to="18ew:~FileUtil" resolve="FileUtil" />
                        <ref role="37wK5l" to="18ew:~FileUtil.getExtension(java.lang.String)" resolve="getExtension" />
                        <node concept="2OqwBi" id="1tEeqpFg8Xx" role="37wK5m">
                          <node concept="37vLTw" id="1tEeqpFg8UU" role="2Oq$k0">
                            <ref role="3cqZAo" node="1tEeqpFg8Hf" resolve="sourceFile" />
                          </node>
                          <node concept="liA8E" id="1tEeqpFg8Xy" role="2OqNvi">
                            <ref role="37wK5l" to="3ju5:~IFile.getName()" resolve="getName" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3clFbJ" id="1tEeqpFg8HV" role="3cqZAp">
                <node concept="3clFbC" id="1tEeqpFg8HW" role="3clFbw">
                  <node concept="37vLTw" id="1tEeqpFg8HX" role="3uHU7B">
                    <ref role="3cqZAo" node="1tEeqpFg8Ho" resolve="modelFactory" />
                  </node>
                  <node concept="10Nm6u" id="1tEeqpFg8HY" role="3uHU7w" />
                </node>
                <node concept="3clFbS" id="1tEeqpFg8I0" role="3clFbx">
                  <node concept="3SKdUt" id="1tEeqpFg8Jz" role="3cqZAp">
                    <node concept="1PaTwC" id="1tEeqpFg8J$" role="1aUNEU">
                      <node concept="3oM_SD" id="1tEeqpFg8JA" role="1PaTwD">
                        <property role="3oM_SC" value="assuming" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JB" role="1PaTwD">
                        <property role="3oM_SC" value="user" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JC" role="1PaTwD">
                        <property role="3oM_SC" value="knows" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JD" role="1PaTwD">
                        <property role="3oM_SC" value="what" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JE" role="1PaTwD">
                        <property role="3oM_SC" value="he's" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JF" role="1PaTwD">
                        <property role="3oM_SC" value="doing" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JG" role="1PaTwD">
                        <property role="3oM_SC" value="and" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JH" role="1PaTwD">
                        <property role="3oM_SC" value="supplied" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JI" role="1PaTwD">
                        <property role="3oM_SC" value="us" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JJ" role="1PaTwD">
                        <property role="3oM_SC" value="with" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JK" role="1PaTwD">
                        <property role="3oM_SC" value="a" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JL" role="1PaTwD">
                        <property role="3oM_SC" value="model" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JM" role="1PaTwD">
                        <property role="3oM_SC" value="file," />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JN" role="1PaTwD">
                        <property role="3oM_SC" value="try" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JO" role="1PaTwD">
                        <property role="3oM_SC" value="default" />
                      </node>
                      <node concept="3oM_SD" id="1tEeqpFg8JP" role="1PaTwD">
                        <property role="3oM_SC" value="factory." />
                      </node>
                    </node>
                  </node>
                  <node concept="3clFbF" id="1tEeqpFg8I1" role="3cqZAp">
                    <node concept="37vLTI" id="1tEeqpFg8I2" role="3clFbG">
                      <node concept="37vLTw" id="1tEeqpFg8I3" role="37vLTJ">
                        <ref role="3cqZAo" node="1tEeqpFg8Ho" resolve="modelFactory" />
                      </node>
                      <node concept="2OqwBi" id="1tEeqpFg8NJ" role="37vLTx">
                        <node concept="37vLTw" id="1tEeqpFg8Kj" role="2Oq$k0">
                          <ref role="3cqZAo" node="1tEeqpFg8Hk" resolve="pf" />
                        </node>
                        <node concept="liA8E" id="1tEeqpFg8NK" role="2OqNvi">
                          <ref role="37wK5l" to="dush:~PersistenceFacade.getDefaultModelFactory()" resolve="getDefaultModelFactory" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3clFbF" id="1tEeqpFg8I5" role="3cqZAp">
                <node concept="37vLTI" id="1tEeqpFg8I6" role="3clFbG">
                  <node concept="37vLTw" id="1tEeqpFg8I7" role="37vLTJ">
                    <ref role="3cqZAo" node="1tEeqpFg8Hr" resolve="source" />
                  </node>
                  <node concept="2ShNRf" id="1tEeqpFg8Kl" role="37vLTx">
                    <node concept="1pGfFk" id="1tEeqpFg8Kz" role="2ShVmc">
                      <ref role="37wK5l" to="ends:~FileDataSource.&lt;init&gt;(jetbrains.mps.vfs.IFile)" resolve="FileDataSource" />
                      <node concept="37vLTw" id="1tEeqpFg8K$" role="37wK5m">
                        <ref role="3cqZAo" node="1tEeqpFg8Hf" resolve="sourceFile" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="1tEeqpFg8HC" role="3clFbx">
            <node concept="3clFbF" id="1tEeqpFg8HD" role="3cqZAp">
              <node concept="37vLTI" id="1tEeqpFg8HE" role="3clFbG">
                <node concept="37vLTw" id="1tEeqpFg8HF" role="37vLTJ">
                  <ref role="3cqZAo" node="1tEeqpFg8Ho" resolve="modelFactory" />
                </node>
                <node concept="2OqwBi" id="1tEeqpFg8NU" role="37vLTx">
                  <node concept="37vLTw" id="1tEeqpFg8KB" role="2Oq$k0">
                    <ref role="3cqZAo" node="1tEeqpFg8Hk" resolve="pf" />
                  </node>
                  <node concept="liA8E" id="1tEeqpFg8NV" role="2OqNvi">
                    <ref role="37wK5l" to="dush:~PersistenceFacade.getModelFactory(org.jetbrains.mps.openapi.persistence.ModelFactoryType)" resolve="getModelFactory" />
                    <node concept="Rm8GO" id="1tEeqpFg8U2" role="37wK5m">
                      <ref role="1Px2BO" to="pa15:~PreinstalledModelFactoryTypes" resolve="PreinstalledModelFactoryTypes" />
                      <ref role="Rm8GQ" to="pa15:~PreinstalledModelFactoryTypes.PER_ROOT_XML" resolve="PER_ROOT_XML" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="1tEeqpFg8HI" role="3cqZAp">
              <node concept="37vLTI" id="1tEeqpFg8HJ" role="3clFbG">
                <node concept="37vLTw" id="1tEeqpFg8HK" role="37vLTJ">
                  <ref role="3cqZAo" node="1tEeqpFg8Hr" resolve="source" />
                </node>
                <node concept="2ShNRf" id="1tEeqpFg8KE" role="37vLTx">
                  <node concept="1pGfFk" id="1tEeqpFg8KR" role="2ShVmc">
                    <ref role="37wK5l" to="pa15:~FilePerRootDataSource.&lt;init&gt;(jetbrains.mps.vfs.IFile)" resolve="FilePerRootDataSource" />
                    <node concept="37vLTw" id="1tEeqpFg8KS" role="37wK5m">
                      <ref role="3cqZAo" node="1tEeqpFg8Hu" resolve="perRootModelFolder" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3J1_TO" id="1tEeqpFg8Js" role="3cqZAp">
          <node concept="3uVAMA" id="1tEeqpFg8Jt" role="1zxBo5">
            <node concept="3clFbS" id="1tEeqpFg8IV" role="1zc67A">
              <node concept="3clFbF" id="1tEeqpFg8IW" role="3cqZAp">
                <node concept="2OqwBi" id="1tEeqpFg8O9" role="3clFbG">
                  <node concept="10M0yZ" id="1tEeqpFg8KV" role="2Oq$k0">
                    <ref role="1PxDUh" to="wyt6:~System" resolve="System" />
                    <ref role="3cqZAo" to="wyt6:~System.out" resolve="out" />
                  </node>
                  <node concept="liA8E" id="1tEeqpFg8Oa" role="2OqNvi">
                    <ref role="37wK5l" to="guwi:~PrintStream.printf(java.lang.String,java.lang.Object...)" resolve="printf" />
                    <node concept="Xl_RD" id="1tEeqpFg8Ob" role="37wK5m">
                      <property role="Xl_RC" value="Conversion of %s\n" />
                    </node>
                    <node concept="37vLTw" id="1tEeqpFg8Oc" role="37wK5m">
                      <ref role="3cqZAo" node="1tEeqpFg8Hf" resolve="sourceFile" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3clFbF" id="1tEeqpFg8J0" role="3cqZAp">
                <node concept="2OqwBi" id="1tEeqpFg8Or" role="3clFbG">
                  <node concept="37vLTw" id="1tEeqpFg8L1" role="2Oq$k0">
                    <ref role="3cqZAo" node="1tEeqpFg8II" resolve="ex" />
                  </node>
                  <node concept="liA8E" id="1tEeqpFg8Os" role="2OqNvi">
                    <ref role="37wK5l" to="wyt6:~Throwable.printStackTrace()" resolve="printStackTrace" />
                  </node>
                </node>
              </node>
              <node concept="YS8fn" id="1tEeqpFg8J3" role="3cqZAp">
                <node concept="37vLTw" id="1tEeqpFg8J2" role="YScLw">
                  <ref role="3cqZAo" node="1tEeqpFg8II" resolve="ex" />
                </node>
              </node>
            </node>
            <node concept="XOnhg" id="1tEeqpFg8II" role="1zc67B">
              <property role="TrG5h" value="ex" />
              <node concept="nSUau" id="1tEeqpFg8IK" role="1tU5fm">
                <node concept="3uibUv" id="1tEeqpFg8IJ" role="nSUat">
                  <ref role="3uigEE" to="wyt6:~RuntimeException" resolve="RuntimeException" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3uVAMA" id="1tEeqpFg8Ju" role="1zxBo5">
            <node concept="3clFbS" id="1tEeqpFg8J5" role="1zc67A">
              <node concept="YS8fn" id="1tEeqpFg8Jb" role="3cqZAp">
                <node concept="2ShNRf" id="1tEeqpFg8L3" role="YScLw">
                  <node concept="1pGfFk" id="1tEeqpFg8Lt" role="2ShVmc">
                    <ref role="37wK5l" to="wyt6:~RuntimeException.&lt;init&gt;(java.lang.String,java.lang.Throwable)" resolve="RuntimeException" />
                    <node concept="2YIFZM" id="1tEeqpFg8Ov" role="37wK5m">
                      <ref role="1Pybhc" to="wyt6:~String" resolve="String" />
                      <ref role="37wK5l" to="wyt6:~String.format(java.lang.String,java.lang.Object...)" resolve="format" />
                      <node concept="Xl_RD" id="1tEeqpFg8Ow" role="37wK5m">
                        <property role="Xl_RC" value="Failed to read the model in the binary format from the file %s" />
                      </node>
                      <node concept="37vLTw" id="1tEeqpFg8Ox" role="37wK5m">
                        <ref role="3cqZAo" node="1tEeqpFg8Hh" resolve="destFile" />
                      </node>
                    </node>
                    <node concept="37vLTw" id="1tEeqpFg8Lx" role="37wK5m">
                      <ref role="3cqZAo" node="1tEeqpFg8IL" resolve="e" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="XOnhg" id="1tEeqpFg8IL" role="1zc67B">
              <property role="TrG5h" value="e" />
              <node concept="nSUau" id="1tEeqpFg8IN" role="1tU5fm">
                <node concept="3uibUv" id="1tEeqpFg8IM" role="nSUat">
                  <ref role="3uigEE" to="dush:~ModelLoadException" resolve="ModelLoadException" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3uVAMA" id="1tEeqpFg8Jv" role="1zxBo5">
            <node concept="3clFbS" id="1tEeqpFg8Jd" role="1zc67A">
              <node concept="YS8fn" id="1tEeqpFg8Jj" role="3cqZAp">
                <node concept="2ShNRf" id="1tEeqpFg8Ly" role="YScLw">
                  <node concept="1pGfFk" id="1tEeqpFg8LW" role="2ShVmc">
                    <ref role="37wK5l" to="wyt6:~RuntimeException.&lt;init&gt;(java.lang.String,java.lang.Throwable)" resolve="RuntimeException" />
                    <node concept="2YIFZM" id="1tEeqpFg8O$" role="37wK5m">
                      <ref role="1Pybhc" to="wyt6:~String" resolve="String" />
                      <ref role="37wK5l" to="wyt6:~String.format(java.lang.String,java.lang.Object...)" resolve="format" />
                      <node concept="Xl_RD" id="1tEeqpFg8O_" role="37wK5m">
                        <property role="Xl_RC" value="Failed to read the model from the file %s" />
                      </node>
                      <node concept="37vLTw" id="1tEeqpFg8OA" role="37wK5m">
                        <ref role="3cqZAo" node="1tEeqpFg8Hf" resolve="sourceFile" />
                      </node>
                    </node>
                    <node concept="37vLTw" id="1tEeqpFg8M0" role="37wK5m">
                      <ref role="3cqZAo" node="1tEeqpFg8IO" resolve="ex" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="XOnhg" id="1tEeqpFg8IO" role="1zc67B">
              <property role="TrG5h" value="ex" />
              <node concept="nSUau" id="1tEeqpFg8IQ" role="1tU5fm">
                <node concept="3uibUv" id="1tEeqpFg8IP" role="nSUat">
                  <ref role="3uigEE" to="guwi:~IOException" resolve="IOException" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3uVAMA" id="1tEeqpFg8Jw" role="1zxBo5">
            <node concept="3clFbS" id="1tEeqpFg8Jl" role="1zc67A">
              <node concept="YS8fn" id="1tEeqpFg8Jr" role="3cqZAp">
                <node concept="2ShNRf" id="1tEeqpFg8M1" role="YScLw">
                  <node concept="1pGfFk" id="1tEeqpFg8Mr" role="2ShVmc">
                    <ref role="37wK5l" to="wyt6:~RuntimeException.&lt;init&gt;(java.lang.String,java.lang.Throwable)" resolve="RuntimeException" />
                    <node concept="2YIFZM" id="1tEeqpFg8OD" role="37wK5m">
                      <ref role="1Pybhc" to="wyt6:~String" resolve="String" />
                      <ref role="37wK5l" to="wyt6:~String.format(java.lang.String,java.lang.Object...)" resolve="format" />
                      <node concept="Xl_RD" id="1tEeqpFg8OE" role="37wK5m">
                        <property role="Xl_RC" value="Failed to write the model in the binary format to the file %s" />
                      </node>
                      <node concept="37vLTw" id="1tEeqpFg8OF" role="37wK5m">
                        <ref role="3cqZAo" node="1tEeqpFg8Hh" resolve="destFile" />
                      </node>
                    </node>
                    <node concept="37vLTw" id="1tEeqpFg8Mv" role="37wK5m">
                      <ref role="3cqZAo" node="1tEeqpFg8IR" resolve="e" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="XOnhg" id="1tEeqpFg8IR" role="1zc67B">
              <property role="TrG5h" value="e" />
              <node concept="nSUau" id="1tEeqpFg8IT" role="1tU5fm">
                <node concept="3uibUv" id="1tEeqpFg8IS" role="nSUat">
                  <ref role="3uigEE" to="dush:~ModelSaveException" resolve="ModelSaveException" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="1tEeqpFg8Ib" role="1zxBo7">
            <node concept="3cpWs8" id="1tEeqpFg8Id" role="3cqZAp">
              <node concept="3cpWsn" id="1tEeqpFg8Ic" role="3cpWs9">
                <property role="TrG5h" value="options" />
                <node concept="3uibUv" id="1tEeqpFg8Ie" role="1tU5fm">
                  <ref role="3uigEE" to="33ny:~List" resolve="List" />
                  <node concept="3uibUv" id="1tEeqpFg8If" role="11_B2D">
                    <ref role="3uigEE" to="dush:~ModelLoadingOption" resolve="ModelLoadingOption" />
                  </node>
                </node>
                <node concept="2ShNRf" id="1tEeqpFg8Mw" role="33vP2m">
                  <node concept="1pGfFk" id="1tEeqpFg8M_" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" to="33ny:~ArrayList.&lt;init&gt;()" resolve="ArrayList" />
                    <node concept="3uibUv" id="1tEeqpFg8MA" role="1pMfVU">
                      <ref role="3uigEE" to="dush:~ModelLoadingOption" resolve="ModelLoadingOption" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="1tEeqpFg8Ii" role="3cqZAp">
              <node concept="2OqwBi" id="1tEeqpFg8QY" role="3clFbG">
                <node concept="37vLTw" id="1tEeqpFg8MD" role="2Oq$k0">
                  <ref role="3cqZAo" node="1tEeqpFg8Ic" resolve="options" />
                </node>
                <node concept="liA8E" id="1tEeqpFg8QZ" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
                  <node concept="Rm8GO" id="1tEeqpFg8U5" role="37wK5m">
                    <ref role="1Px2BO" to="pa15:~MetaModelInfoProvider$MetaInfoLoadingOption" resolve="MetaModelInfoProvider.MetaInfoLoadingOption" />
                    <ref role="Rm8GQ" to="pa15:~MetaModelInfoProvider$MetaInfoLoadingOption.KEEP_READ" resolve="KEEP_READ" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="1tEeqpFg8Il" role="3cqZAp">
              <node concept="37vLTw" id="1tEeqpFg8Im" role="3clFbw">
                <ref role="3cqZAo" node="1XAHtgEFbZy" resolve="myStripImplementation" />
              </node>
              <node concept="3clFbS" id="1tEeqpFg8Io" role="3clFbx">
                <node concept="3clFbF" id="1tEeqpFg8Ip" role="3cqZAp">
                  <node concept="2OqwBi" id="1tEeqpFg8Tj" role="3clFbG">
                    <node concept="37vLTw" id="1tEeqpFg8MI" role="2Oq$k0">
                      <ref role="3cqZAo" node="1tEeqpFg8Ic" resolve="options" />
                    </node>
                    <node concept="liA8E" id="1tEeqpFg8Tk" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
                      <node concept="Rm8GO" id="1tEeqpFg8U8" role="37wK5m">
                        <ref role="1Px2BO" to="pa15:~DefaultModelPersistence$ContentLoadingExtentOptions" resolve="DefaultModelPersistence.ContentLoadingExtentOptions" />
                        <ref role="Rm8GQ" to="pa15:~DefaultModelPersistence$ContentLoadingExtentOptions.STRIP_IMPLEMENTATION" resolve="STRIP_IMPLEMENTATION" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="1tEeqpFg8It" role="3cqZAp">
              <node concept="3cpWsn" id="1tEeqpFg8Is" role="3cpWs9">
                <property role="TrG5h" value="model" />
                <node concept="3uibUv" id="1tEeqpFg8Iu" role="1tU5fm">
                  <ref role="3uigEE" to="mhbf:~SModel" resolve="SModel" />
                </node>
                <node concept="2OqwBi" id="1tEeqpFg8Tv" role="33vP2m">
                  <node concept="37vLTw" id="1tEeqpFg8MN" role="2Oq$k0">
                    <ref role="3cqZAo" node="1tEeqpFg8Ho" resolve="modelFactory" />
                  </node>
                  <node concept="liA8E" id="1tEeqpFg8Tw" role="2OqNvi">
                    <ref role="37wK5l" to="dush:~ModelFactory.load(org.jetbrains.mps.openapi.persistence.DataSource,org.jetbrains.mps.openapi.persistence.ModelLoadingOption...)" resolve="load" />
                    <node concept="37vLTw" id="1tEeqpFg8Tx" role="37wK5m">
                      <ref role="3cqZAo" node="1tEeqpFg8Hr" resolve="source" />
                    </node>
                    <node concept="2OqwBi" id="1tEeqpFg8Xe" role="37wK5m">
                      <node concept="37vLTw" id="1tEeqpFg8Ub" role="2Oq$k0">
                        <ref role="3cqZAo" node="1tEeqpFg8Ic" resolve="options" />
                      </node>
                      <node concept="liA8E" id="1tEeqpFg8Xf" role="2OqNvi">
                        <ref role="37wK5l" to="33ny:~List.toArray(java.lang.Object[])" resolve="toArray" />
                        <node concept="2ShNRf" id="1tEeqpFg8Xg" role="37wK5m">
                          <node concept="3$_iS1" id="1tEeqpFg8Xh" role="2ShVmc">
                            <node concept="3$GHV9" id="1tEeqpFg8Xi" role="3$GQph">
                              <node concept="3cmrfG" id="1tEeqpFg8Xj" role="3$I4v7">
                                <property role="3cmrfH" value="0" />
                              </node>
                            </node>
                            <node concept="3uibUv" id="1tEeqpFg8Xk" role="3$_nBY">
                              <ref role="3uigEE" to="dush:~ModelLoadingOption" resolve="ModelLoadingOption" />
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="1tEeqpFg8IB" role="3cqZAp">
              <node concept="2OqwBi" id="1tEeqpFg8UM" role="3clFbG">
                <node concept="2OqwBi" id="1tEeqpFg8TT" role="2Oq$k0">
                  <node concept="37vLTw" id="1tEeqpFg8N6" role="2Oq$k0">
                    <ref role="3cqZAo" node="1tEeqpFg8Hk" resolve="pf" />
                  </node>
                  <node concept="liA8E" id="1tEeqpFg8TU" role="2OqNvi">
                    <ref role="37wK5l" to="dush:~PersistenceFacade.getModelFactory(java.lang.String)" resolve="getModelFactory" />
                    <node concept="10M0yZ" id="1tEeqpFg8Xn" role="37wK5m">
                      <ref role="1PxDUh" to="z1c3:~MPSExtentions" resolve="MPSExtentions" />
                      <ref role="3cqZAo" to="z1c3:~MPSExtentions.MODEL_BINARY" resolve="MODEL_BINARY" />
                    </node>
                  </node>
                </node>
                <node concept="liA8E" id="1tEeqpFg8UN" role="2OqNvi">
                  <ref role="37wK5l" to="dush:~ModelFactory.save(org.jetbrains.mps.openapi.model.SModel,org.jetbrains.mps.openapi.persistence.DataSource)" resolve="save" />
                  <node concept="37vLTw" id="1tEeqpFg8UO" role="37wK5m">
                    <ref role="3cqZAo" node="1tEeqpFg8Is" resolve="model" />
                  </node>
                  <node concept="2ShNRf" id="1tEeqpFg8UP" role="37wK5m">
                    <node concept="1pGfFk" id="1tEeqpFg8UQ" role="2ShVmc">
                      <ref role="37wK5l" to="ends:~FileDataSource.&lt;init&gt;(jetbrains.mps.vfs.IFile)" resolve="FileDataSource" />
                      <node concept="37vLTw" id="1tEeqpFg8UR" role="37wK5m">
                        <ref role="3cqZAo" node="1tEeqpFg8Hh" resolve="destFile" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="1tEeqpFg8Jx" role="1B3o_S" />
      <node concept="3cqZAl" id="1tEeqpFg8Jy" role="3clF45" />
    </node>
    <node concept="2tJIrI" id="1XAHtgEIL0l" role="jymVt" />
    <node concept="2YIFZL" id="1tEeqpFgfxk" role="jymVt">
      <property role="TrG5h" value="getPerRootModelFolder" />
      <node concept="37vLTG" id="1tEeqpFgfxl" role="3clF46">
        <property role="TrG5h" value="file" />
        <node concept="3uibUv" id="1tEeqpFgfxm" role="1tU5fm">
          <ref role="3uigEE" to="3ju5:~IFile" resolve="IFile" />
        </node>
      </node>
      <node concept="3clFbS" id="1tEeqpFgfxn" role="3clF47">
        <node concept="3clFbJ" id="1tEeqpFgfxo" role="3cqZAp">
          <node concept="2OqwBi" id="1tEeqpFgfyx" role="3clFbw">
            <node concept="37vLTw" id="1tEeqpFgfyd" role="2Oq$k0">
              <ref role="3cqZAo" node="1tEeqpFgfxl" resolve="file" />
            </node>
            <node concept="liA8E" id="1tEeqpFgfyy" role="2OqNvi">
              <ref role="37wK5l" to="3ju5:~IFile.isDirectory()" resolve="isDirectory" />
            </node>
          </node>
          <node concept="3clFbS" id="1tEeqpFgfxr" role="3clFbx">
            <node concept="3cpWs6" id="1tEeqpFgfxs" role="3cqZAp">
              <node concept="37vLTw" id="1tEeqpFgfxt" role="3cqZAk">
                <ref role="3cqZAo" node="1tEeqpFgfxl" resolve="file" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="1tEeqpFgfxu" role="3cqZAp">
          <node concept="2OqwBi" id="1tEeqpFgfyN" role="3clFbw">
            <node concept="10M0yZ" id="1tEeqpFgfyh" role="2Oq$k0">
              <ref role="1PxDUh" to="z1c3:~MPSExtentions" resolve="MPSExtentions" />
              <ref role="3cqZAo" to="z1c3:~MPSExtentions.DOT_MODEL_HEADER" resolve="DOT_MODEL_HEADER" />
            </node>
            <node concept="liA8E" id="1tEeqpFgfyO" role="2OqNvi">
              <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
              <node concept="2OqwBi" id="1tEeqpFgfze" role="37wK5m">
                <node concept="37vLTw" id="1tEeqpFgfz3" role="2Oq$k0">
                  <ref role="3cqZAo" node="1tEeqpFgfxl" resolve="file" />
                </node>
                <node concept="liA8E" id="1tEeqpFgfzf" role="2OqNvi">
                  <ref role="37wK5l" to="3ju5:~IFile.getName()" resolve="getName" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="1tEeqpFgfxy" role="3clFbx">
            <node concept="3cpWs6" id="1tEeqpFgfxz" role="3cqZAp">
              <node concept="2OqwBi" id="1tEeqpFgfyZ" role="3cqZAk">
                <node concept="37vLTw" id="1tEeqpFgfym" role="2Oq$k0">
                  <ref role="3cqZAo" node="1tEeqpFgfxl" resolve="file" />
                </node>
                <node concept="liA8E" id="1tEeqpFgfz0" role="2OqNvi">
                  <ref role="37wK5l" to="3ju5:~IFile.getParent()" resolve="getParent" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="1tEeqpFgfx_" role="3cqZAp">
          <node concept="10Nm6u" id="1tEeqpFgfxA" role="3cqZAk" />
        </node>
      </node>
      <node concept="3Tm6S6" id="1tEeqpFgfxB" role="1B3o_S" />
      <node concept="3uibUv" id="1tEeqpFgfxC" role="3clF45">
        <ref role="3uigEE" to="3ju5:~IFile" resolve="IFile" />
      </node>
      <node concept="P$JXv" id="1tEeqpFgfxD" role="lGtFl">
        <node concept="1PaTwC" id="1tEeqpFgfxE" role="1Vez_I">
          <node concept="3oM_SD" id="1tEeqpFgfxF" role="1PaTwD">
            <property role="3oM_SC" value="" />
          </node>
        </node>
        <node concept="x79VA" id="1tEeqpFgfxG" role="3nqlJM">
          <node concept="1PaTwC" id="1tEeqpFgfxH" role="1Vez_I">
            <node concept="3oM_SD" id="1tEeqpFgfxJ" role="1PaTwD">
              <property role="3oM_SC" value="the" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfxK" role="1PaTwD">
              <property role="3oM_SC" value="folder" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfxL" role="1PaTwD">
              <property role="3oM_SC" value="of" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfxM" role="1PaTwD">
              <property role="3oM_SC" value="a" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfxN" role="1PaTwD">
              <property role="3oM_SC" value="file-per-root" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfxO" role="1PaTwD">
              <property role="3oM_SC" value="model" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfxP" role="1PaTwD">
              <property role="3oM_SC" value="when" />
            </node>
            <node concept="1Vtdud" id="1tEeqpFgfxQ" role="1PaTwD">
              <node concept="1VuTSG" id="1tEeqpFgfxR" role="1Vtduc">
                <node concept="1PaTwC" id="1tEeqpFgfxS" role="2JaDBN">
                  <node concept="3oM_SD" id="1tEeqpFgfxU" role="1PaTwD">
                    <property role="3oM_SC" value="file" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfxV" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfxW" role="1PaTwD">
              <property role="3oM_SC" value="is" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfxX" role="1PaTwD">
              <property role="3oM_SC" value="that" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfxY" role="1PaTwD">
              <property role="3oM_SC" value="folder" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfxZ" role="1PaTwD">
              <property role="3oM_SC" value="or" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfy0" role="1PaTwD">
              <property role="3oM_SC" value="its" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfy1" role="1PaTwD">
              <property role="3oM_SC" value="model" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfy2" role="1PaTwD">
              <property role="3oM_SC" value="header" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfy3" role="1PaTwD">
              <property role="3oM_SC" value="file," />
            </node>
            <node concept="1Vtdud" id="1tEeqpFgfy4" role="1PaTwD">
              <node concept="1VuTSG" id="1tEeqpFgfy5" role="1Vtduc">
                <node concept="1PaTwC" id="1tEeqpFgfy6" role="2JaDBN">
                  <node concept="3oM_SD" id="1tEeqpFgfy8" role="1PaTwD">
                    <property role="3oM_SC" value="null" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfy9" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="1tEeqpFgfya" role="1PaTwD">
              <property role="3oM_SC" value="otherwise" />
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
</model>

