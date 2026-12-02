<?xml version="1.0" encoding="UTF-8"?>
<model ref="r:539fc94d-6594-4105-bb3c-60718c110a18(jetbrains.mps.ide.httpsupport.tests.plugin)">
  <persistence version="9" />
  <languages>
    <use id="817e4e70-961e-4a95-98a1-15e9f32231f1" name="jetbrains.mps.ide.httpsupport" version="0" />
    <use id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage" version="12" />
  </languages>
  <imports>
    <import index="i5cy" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util.concurrent.atomic(JDK/)" />
    <import index="z1c3" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.project(MPS.Core/)" />
    <import index="w0gx" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.project.structure.modules(MPS.Core/)" />
    <import index="w1kc" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel(MPS.Core/)" />
    <import index="31cb" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.extapi.module(MPS.Core/)" />
    <import index="g3l6" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.extapi.model(MPS.Core/)" />
    <import index="wyuk" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.components(MPS.Core/)" />
    <import index="3ju5" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.vfs(MPS.Core/)" />
    <import index="18ew" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.util(MPS.Core/)" />
    <import index="mhbf" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.model(MPS.OpenAPI/)" />
    <import index="lui2" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.module(MPS.OpenAPI/)" />
    <import index="guwi" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.io(JDK/)" />
    <import index="33ny" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util(JDK/)" />
    <import index="eoo2" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.nio.file(JDK/)" />
    <import index="wyt6" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.lang(JDK/)" />
  </imports>
  <registry>
    <language id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage">
      <concept id="1215693861676" name="jetbrains.mps.baseLanguage.structure.BaseAssignmentExpression" flags="nn" index="d038R">
        <child id="1068498886297" name="rValue" index="37vLTx" />
        <child id="1068498886295" name="lValue" index="37vLTJ" />
      </concept>
      <concept id="1153417849900" name="jetbrains.mps.baseLanguage.structure.GreaterThanOrEqualsExpression" flags="nn" index="2d3UOw" />
      <concept id="1202948039474" name="jetbrains.mps.baseLanguage.structure.InstanceMethodCallOperation" flags="nn" index="liA8E" />
      <concept id="1465982738277781862" name="jetbrains.mps.baseLanguage.structure.PlaceholderMember" flags="nn" index="2tJIrI" />
      <concept id="1239709250944" name="jetbrains.mps.baseLanguage.structure.PrefixIncrementExpression" flags="nn" index="2$rviw" />
      <concept id="1239714755177" name="jetbrains.mps.baseLanguage.structure.AbstractUnaryNumberOperation" flags="nn" index="2$Kvd9">
        <child id="1239714902950" name="expression" index="2$L3a6" />
      </concept>
      <concept id="1173175405605" name="jetbrains.mps.baseLanguage.structure.ArrayAccessExpression" flags="nn" index="AH0OO">
        <child id="1173175577737" name="index" index="AHEQo" />
        <child id="1173175590490" name="array" index="AHHXb" />
      </concept>
      <concept id="1188207840427" name="jetbrains.mps.baseLanguage.structure.AnnotationInstance" flags="nn" index="2AHcQZ">
        <reference id="1188208074048" name="annotation" index="2AI5Lk" />
      </concept>
      <concept id="1188208481402" name="jetbrains.mps.baseLanguage.structure.HasAnnotation" flags="ngI" index="2AJDlI">
        <child id="1188208488637" name="annotation" index="2AJF6D" />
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
      <concept id="1137021947720" name="jetbrains.mps.baseLanguage.structure.ConceptFunction" flags="in" index="2VMwT0">
        <child id="1137022507850" name="body" index="2VODD2" />
      </concept>
      <concept id="1070462154015" name="jetbrains.mps.baseLanguage.structure.StaticFieldDeclaration" flags="ig" index="Wx3nA">
        <property id="6468716278899126575" name="isVolatile" index="2dlcS1" />
        <property id="6468716278899125786" name="isTransient" index="2dld4O" />
      </concept>
      <concept id="1070475354124" name="jetbrains.mps.baseLanguage.structure.ThisExpression" flags="nn" index="Xjq3P" />
      <concept id="1070475587102" name="jetbrains.mps.baseLanguage.structure.SuperConstructorInvocation" flags="nn" index="XkiVB" />
      <concept id="1070475926800" name="jetbrains.mps.baseLanguage.structure.StringLiteral" flags="nn" index="Xl_RD">
        <property id="1070475926801" name="value" index="Xl_RC" />
      </concept>
      <concept id="1182160077978" name="jetbrains.mps.baseLanguage.structure.AnonymousClassCreator" flags="nn" index="YeOm9">
        <child id="1182160096073" name="cls" index="YeSDq" />
      </concept>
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
      <concept id="1070534370425" name="jetbrains.mps.baseLanguage.structure.IntegerType" flags="in" index="10Oyi0" />
      <concept id="1070534644030" name="jetbrains.mps.baseLanguage.structure.BooleanType" flags="in" index="10P_77" />
      <concept id="1070534760951" name="jetbrains.mps.baseLanguage.structure.ArrayType" flags="in" index="10Q1$e">
        <child id="1070534760952" name="componentType" index="10Q1$1" />
      </concept>
      <concept id="1070534934090" name="jetbrains.mps.baseLanguage.structure.CastExpression" flags="nn" index="10QFUN">
        <child id="1070534934091" name="type" index="10QFUM" />
        <child id="1070534934092" name="expression" index="10QFUP" />
      </concept>
      <concept id="1068390468200" name="jetbrains.mps.baseLanguage.structure.FieldDeclaration" flags="ig" index="312cEg" />
      <concept id="1068390468198" name="jetbrains.mps.baseLanguage.structure.ClassConcept" flags="ig" index="312cEu">
        <child id="1095933932569" name="implementedInterface" index="EKbjA" />
        <child id="1165602531693" name="superclass" index="1zkMxy" />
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
      <concept id="1225271177708" name="jetbrains.mps.baseLanguage.structure.StringType" flags="in" index="17QB3L" />
      <concept id="4972933694980447171" name="jetbrains.mps.baseLanguage.structure.BaseVariableDeclaration" flags="ng" index="19Szcq">
        <child id="5680397130376446158" name="type" index="1tU5fm" />
      </concept>
      <concept id="4269842503726207156" name="jetbrains.mps.baseLanguage.structure.LongLiteral" flags="nn" index="1adDum">
        <property id="4269842503726207157" name="value" index="1adDun" />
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
        <child id="1068580123160" name="condition" index="3clFbw" />
        <child id="1068580123161" name="ifTrue" index="3clFbx" />
      </concept>
      <concept id="1068580123136" name="jetbrains.mps.baseLanguage.structure.StatementList" flags="sn" stub="5293379017992965193" index="3clFbS">
        <child id="1068581517665" name="statement" index="3cqZAp" />
      </concept>
      <concept id="1068580123137" name="jetbrains.mps.baseLanguage.structure.BooleanConstant" flags="nn" index="3clFbT" />
      <concept id="1068580123140" name="jetbrains.mps.baseLanguage.structure.ConstructorDeclaration" flags="ig" index="3clFbW" />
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
      <concept id="1068581242869" name="jetbrains.mps.baseLanguage.structure.MinusExpression" flags="nn" index="3cpWsd" />
      <concept id="1068581242863" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclaration" flags="nr" index="3cpWsn" />
      <concept id="1068581517677" name="jetbrains.mps.baseLanguage.structure.VoidType" flags="in" index="3cqZAl" />
      <concept id="1079359253375" name="jetbrains.mps.baseLanguage.structure.ParenthesizedExpression" flags="nn" index="1eOMI4">
        <child id="1079359253376" name="expression" index="1eOMHV" />
      </concept>
      <concept id="1081516740877" name="jetbrains.mps.baseLanguage.structure.NotExpression" flags="nn" index="3fqX7Q">
        <child id="1081516765348" name="expression" index="3fr31v" />
      </concept>
      <concept id="1204053956946" name="jetbrains.mps.baseLanguage.structure.IMethodCall" flags="ngI" index="1ndlxa">
        <reference id="1068499141037" name="baseMethodDeclaration" index="37wK5l" />
        <child id="1068499141038" name="actualArgument" index="37wK5m" />
      </concept>
      <concept id="1073063089578" name="jetbrains.mps.baseLanguage.structure.SuperMethodCall" flags="nn" index="3nyPlj" />
      <concept id="1212685548494" name="jetbrains.mps.baseLanguage.structure.ClassCreator" flags="nn" index="1pGfFk">
        <child id="1212687122400" name="typeParameter" index="1pMfVU" />
      </concept>
      <concept id="1107461130800" name="jetbrains.mps.baseLanguage.structure.Classifier" flags="ng" index="3pOWGL">
        <property id="2791683072064593257" name="packageName" index="2HnT6v" />
        <child id="5375687026011219971" name="member" index="jymVt" unordered="true" />
      </concept>
      <concept id="7812454656619025416" name="jetbrains.mps.baseLanguage.structure.MethodDeclaration" flags="ng" index="1rXfSm">
        <property id="8355037393041754995" name="isNative" index="2aFKle" />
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
      <concept id="1214918975462" name="jetbrains.mps.baseLanguage.structure.PostfixDecrementExpression" flags="nn" index="3uO5VW" />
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
      <concept id="1144231330558" name="jetbrains.mps.baseLanguage.structure.ForStatement" flags="nn" index="1Dw8fO">
        <child id="1144231399730" name="condition" index="1Dwp0S" />
        <child id="1144231408325" name="iteration" index="1Dwrff" />
      </concept>
      <concept id="1146644602865" name="jetbrains.mps.baseLanguage.structure.PublicVisibility" flags="nn" index="3Tm1VV" />
      <concept id="1146644623116" name="jetbrains.mps.baseLanguage.structure.PrivateVisibility" flags="nn" index="3Tm6S6" />
      <concept id="1116615150612" name="jetbrains.mps.baseLanguage.structure.ClassifierClassExpression" flags="nn" index="3VsKOn">
        <reference id="1116615189566" name="classifier" index="3VsUkX" />
      </concept>
      <concept id="1170345865475" name="jetbrains.mps.baseLanguage.structure.AnonymousClass" flags="ig" index="1Y3b0j">
        <reference id="1170346070688" name="classifier" index="1Y3XeK" />
      </concept>
    </language>
    <language id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core">
      <concept id="1169194658468" name="jetbrains.mps.lang.core.structure.INamedConcept" flags="ngI" index="TrEIO">
        <property id="1169194664001" name="name" index="TrG5h" />
      </concept>
    </language>
    <language id="817e4e70-961e-4a95-98a1-15e9f32231f1" name="jetbrains.mps.ide.httpsupport">
      <concept id="5573986434797682998" name="jetbrains.mps.ide.httpsupport.structure.HandleRequestFunction" flags="ig" index="pF8on" />
      <concept id="5573986434797765074" name="jetbrains.mps.ide.httpsupport.structure.HttpRequestParameter" flags="ng" index="pFkrN" />
      <concept id="5573986434797590400" name="jetbrains.mps.ide.httpsupport.structure.RequestHandler" flags="ng" index="pFx2x">
        <child id="5573986434797811183" name="handleFunction" index="pCJbe" />
        <child id="6004610301070397386" name="canHandleFunction" index="qDQqb" />
        <child id="6040064942661848825" name="queryPrefix" index="std7D" />
        <child id="3520791039919950128" name="handledMethods" index="3e4HnV" unordered="true" />
        <child id="2332657309400291202" name="queryParameters" index="3_QDjO" />
      </concept>
      <concept id="6004610301070373654" name="jetbrains.mps.ide.httpsupport.structure.CanHandleRequestFunction" flags="ig" index="qDXDn" />
      <concept id="6040064942661848791" name="jetbrains.mps.ide.httpsupport.structure.QueryPath" flags="ng" index="std77">
        <child id="6040064942661848818" name="segmetns" index="std7y" />
      </concept>
      <concept id="6040064942661848792" name="jetbrains.mps.ide.httpsupport.structure.QuerySegment" flags="ng" index="std78">
        <property id="6040064942662280271" name="segment" index="svBHv" />
      </concept>
      <concept id="3520791039919950248" name="jetbrains.mps.ide.httpsupport.structure.HttpMethod_Post" flags="ng" index="3e4Hlz" />
      <concept id="3520791039919950202" name="jetbrains.mps.ide.httpsupport.structure.HttpMethod_Get" flags="ng" index="3e4HmL" />
      <concept id="4403308017441446661" name="jetbrains.mps.ide.httpsupport.structure.DeserializeFunction" flags="ig" index="3l8qDa" />
      <concept id="4403308017441390372" name="jetbrains.mps.ide.httpsupport.structure.ValueToSerializeParameter" flags="ng" index="3l8CTF" />
      <concept id="4403308017441350905" name="jetbrains.mps.ide.httpsupport.structure.SerializeFunction" flags="ig" index="3l8LmQ" />
      <concept id="4403308017441359332" name="jetbrains.mps.ide.httpsupport.structure.SerializedValueParameter" flags="ng" index="3l8RiF" />
      <concept id="4403308017441329222" name="jetbrains.mps.ide.httpsupport.structure.ParameterConverterDeclaration" flags="ng" index="3l8Y49">
        <child id="4403308017441446657" name="deserializeFunctinon" index="3l8qDe" />
        <child id="4403308017441446654" name="serializeFunction" index="3l8qIL" />
        <child id="4403308017441335723" name="parameterType" index="3l8Xz$" />
        <child id="3286885855910474336" name="defaultValueFunction" index="1vkuW_" />
      </concept>
      <concept id="3286885855910473564" name="jetbrains.mps.ide.httpsupport.structure.DefaultValueFunction" flags="ig" index="1vkv8p" />
      <concept id="3465992077578729664" name="jetbrains.mps.ide.httpsupport.structure.HttpMethod_ANY" flags="ng" index="1yv5mI" />
      <concept id="2332657309400452757" name="jetbrains.mps.ide.httpsupport.structure.QueryParameterReference" flags="ng" index="3_PKRz">
        <reference id="2332657309400452758" name="queryParameter" index="3_PKRw" />
      </concept>
      <concept id="2332657309400282169" name="jetbrains.mps.ide.httpsupport.structure.QueryParameter" flags="ng" index="3_QJtf">
        <property id="2332657309400282173" name="required" index="3_QJtb" />
        <child id="5111696079053634063" name="parameterConverter" index="1TjXUf" />
      </concept>
      <concept id="5111696079053507374" name="jetbrains.mps.ide.httpsupport.structure.DefaultParameterConverter" flags="ng" index="1TjqYI">
        <child id="5111696079053507400" name="parameterType" index="1TjqZ8" />
      </concept>
      <concept id="5111696079053501541" name="jetbrains.mps.ide.httpsupport.structure.ParameterConverterReference" flags="ng" index="1Tjt3_">
        <reference id="5111696079053501542" name="declaration" index="1Tjt3A" />
      </concept>
      <concept id="6886330673564897217" name="jetbrains.mps.ide.httpsupport.structure.ResponseSendOperation" flags="ng" index="1W9Qq2">
        <property id="6886330673564897341" name="type" index="1W9R_Y" />
        <child id="6886330673564897343" name="buffer" index="1W9R_W" />
      </concept>
    </language>
  </registry>
  <node concept="pFx2x" id="toFl8p7rjL">
    <property role="TrG5h" value="RH_simple" />
    <node concept="std77" id="toFl8p7rjM" role="std7D">
      <node concept="std78" id="toFl8p7rka" role="std7y">
        <property role="svBHv" value="handlerTest" />
      </node>
      <node concept="std78" id="toFl8p7rkd" role="std7y">
        <property role="svBHv" value="simple" />
      </node>
    </node>
    <node concept="pF8on" id="toFl8p7rjN" role="pCJbe">
      <node concept="3clFbS" id="toFl8p7rjO" role="2VODD2">
        <node concept="3clFbF" id="toFl8p7rlp" role="3cqZAp">
          <node concept="2OqwBi" id="toFl8p7rrf" role="3clFbG">
            <node concept="pFkrN" id="toFl8p7rlo" role="2Oq$k0" />
            <node concept="1W9Qq2" id="toFl8p7rwL" role="2OqNvi">
              <property role="1W9R_Y" value="text/plain" />
              <node concept="Xl_RD" id="toFl8p7ry_" role="1W9R_W">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="pFx2x" id="toFl8p7rPN">
    <property role="TrG5h" value="RH_requiredParams" />
    <node concept="3_QJtf" id="toFl8p7rXq" role="3_QDjO">
      <property role="TrG5h" value="param" />
      <property role="3_QJtb" value="true" />
      <node concept="1TjqYI" id="toFl8p7s3F" role="1TjXUf">
        <node concept="3uibUv" id="toFl8p7s5H" role="1TjqZ8">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
    </node>
    <node concept="std77" id="toFl8p7rPO" role="std7D">
      <node concept="std78" id="toFl8p7rQ9" role="std7y">
        <property role="svBHv" value="handlerTest" />
      </node>
      <node concept="std78" id="toFl8p7rQe" role="std7y">
        <property role="svBHv" value="requiredParams" />
      </node>
    </node>
    <node concept="pF8on" id="toFl8p7rPP" role="pCJbe">
      <node concept="3clFbS" id="toFl8p7rPQ" role="2VODD2">
        <node concept="3clFbF" id="toFl8p7s6I" role="3cqZAp">
          <node concept="2OqwBi" id="toFl8p7sda" role="3clFbG">
            <node concept="pFkrN" id="toFl8p7s6H" role="2Oq$k0" />
            <node concept="1W9Qq2" id="toFl8p7sh_" role="2OqNvi">
              <property role="1W9R_Y" value="text/plain" />
              <node concept="Xl_RD" id="toFl8p7sjp" role="1W9R_W">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="pFx2x" id="toFl8p7sxN">
    <property role="TrG5h" value="RH_conditional" />
    <node concept="3_QJtf" id="toFl8p7syr" role="3_QDjO">
      <property role="TrG5h" value="param" />
      <node concept="1TjqYI" id="toFl8p7sy$" role="1TjXUf">
        <node concept="17QB3L" id="toFl8p7szA" role="1TjqZ8" />
      </node>
    </node>
    <node concept="std77" id="toFl8p7sxO" role="std7D">
      <node concept="std78" id="toFl8p7sy5" role="std7y">
        <property role="svBHv" value="handlerTest" />
      </node>
      <node concept="std78" id="toFl8p7sy8" role="std7y">
        <property role="svBHv" value="conditional" />
      </node>
    </node>
    <node concept="pF8on" id="toFl8p7sxP" role="pCJbe">
      <node concept="3clFbS" id="toFl8p7sxQ" role="2VODD2">
        <node concept="3clFbF" id="toFl8p7vtC" role="3cqZAp">
          <node concept="2OqwBi" id="toFl8p7vtE" role="3clFbG">
            <node concept="pFkrN" id="toFl8p7vtF" role="2Oq$k0" />
            <node concept="1W9Qq2" id="toFl8p7vtG" role="2OqNvi">
              <property role="1W9R_Y" value="text/plain" />
              <node concept="Xl_RD" id="toFl8p7vtH" role="1W9R_W">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="qDXDn" id="toFl8p7sSA" role="qDQqb">
      <node concept="3clFbS" id="toFl8p7sSB" role="2VODD2">
        <node concept="3clFbF" id="toFl8p7sZK" role="3cqZAp">
          <node concept="2OqwBi" id="toFl8p7tfd" role="3clFbG">
            <node concept="3_PKRz" id="toFl8p7sZJ" role="2Oq$k0">
              <ref role="3_PKRw" node="toFl8p7syr" resolve="param" />
            </node>
            <node concept="liA8E" id="toFl8p7twm" role="2OqNvi">
              <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
              <node concept="Xl_RD" id="toFl8p7uhZ" role="37wK5m">
                <property role="Xl_RC" value="param" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="pFx2x" id="toFl8p7vwC">
    <property role="TrG5h" value="RH_exception" />
    <node concept="std77" id="toFl8p7vwD" role="std7D">
      <node concept="std78" id="toFl8p7vwU" role="std7y">
        <property role="svBHv" value="handlerTest" />
      </node>
      <node concept="std78" id="toFl8p7vwX" role="std7y">
        <property role="svBHv" value="exception" />
      </node>
    </node>
    <node concept="pF8on" id="toFl8p7vwE" role="pCJbe">
      <node concept="3clFbS" id="toFl8p7vwF" role="2VODD2">
        <node concept="YS8fn" id="toFl8p7vx0" role="3cqZAp">
          <node concept="2ShNRf" id="toFl8p7v$g" role="YScLw">
            <node concept="1pGfFk" id="toFl8p7vCZ" role="2ShVmc">
              <ref role="37wK5l" to="wyt6:~Exception.&lt;init&gt;(java.lang.String)" resolve="Exception" />
              <node concept="Xl_RD" id="toFl8p7vF8" role="37wK5m">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="pFx2x" id="toFl8p7vJX">
    <property role="TrG5h" value="RH_turnBack1" />
    <node concept="3_QJtf" id="toFl8p7vKl" role="3_QDjO">
      <property role="TrG5h" value="param" />
      <node concept="1TjqYI" id="toFl8p7vKr" role="1TjXUf">
        <node concept="17QB3L" id="toFl8p7vLt" role="1TjqZ8" />
      </node>
    </node>
    <node concept="std77" id="toFl8p7vJY" role="std7D">
      <node concept="std78" id="toFl8p7vKf" role="std7y">
        <property role="svBHv" value="handlerTest" />
      </node>
      <node concept="std78" id="toFl8p7vKi" role="std7y">
        <property role="svBHv" value="turnBack1" />
      </node>
    </node>
    <node concept="pF8on" id="toFl8p7vJZ" role="pCJbe">
      <node concept="3clFbS" id="toFl8p7vK0" role="2VODD2">
        <node concept="3clFbF" id="toFl8p7w6u" role="3cqZAp">
          <node concept="2OqwBi" id="toFl8p7w9w" role="3clFbG">
            <node concept="pFkrN" id="toFl8p7w6t" role="2Oq$k0" />
            <node concept="1W9Qq2" id="toFl8p7whN" role="2OqNvi">
              <property role="1W9R_Y" value="text/plain" />
              <node concept="3_PKRz" id="toFl8p7wt6" role="1W9R_W">
                <ref role="3_PKRw" node="toFl8p7vKl" resolve="param" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="pFx2x" id="toFl8p7wyV">
    <property role="TrG5h" value="RH_turnBack2" />
    <node concept="3_QJtf" id="toFl8p7wzv" role="3_QDjO">
      <property role="TrG5h" value="param" />
      <node concept="1Tjt3_" id="toFl8p7$Np" role="1TjXUf">
        <ref role="1Tjt3A" node="toFl8p7wzC" resolve="testConverter" />
      </node>
    </node>
    <node concept="std77" id="toFl8p7wyW" role="std7D">
      <node concept="std78" id="toFl8p7wzf" role="std7y">
        <property role="svBHv" value="handlerTest" />
      </node>
      <node concept="std78" id="toFl8p7wzi" role="std7y">
        <property role="svBHv" value="turnBack2" />
      </node>
    </node>
    <node concept="pF8on" id="toFl8p7wyX" role="pCJbe">
      <node concept="3clFbS" id="toFl8p7wyY" role="2VODD2">
        <node concept="3clFbF" id="toFl8p7$VX" role="3cqZAp">
          <node concept="2OqwBi" id="toFl8p7$VY" role="3clFbG">
            <node concept="pFkrN" id="toFl8p7$VZ" role="2Oq$k0" />
            <node concept="1W9Qq2" id="toFl8p7$W0" role="2OqNvi">
              <property role="1W9R_Y" value="text/plain" />
              <node concept="3_PKRz" id="toFl8p7$W1" role="1W9R_W">
                <ref role="3_PKRw" node="toFl8p7wzv" resolve="param" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="3l8Y49" id="toFl8p7wzC">
    <property role="TrG5h" value="testConverter" />
    <node concept="17QB3L" id="toFl8p7wHT" role="3l8Xz$" />
    <node concept="3l8LmQ" id="toFl8p7wzE" role="3l8qIL">
      <node concept="3clFbS" id="toFl8p7wzF" role="2VODD2">
        <node concept="3clFbF" id="toFl8p7wQc" role="3cqZAp">
          <node concept="3cpWs3" id="toFl8p7xbf" role="3clFbG">
            <node concept="Xl_RD" id="toFl8p7xjP" role="3uHU7w">
              <property role="Xl_RC" value=" serialized" />
            </node>
            <node concept="3l8CTF" id="toFl8p7xD7" role="3uHU7B" />
          </node>
        </node>
      </node>
    </node>
    <node concept="3l8qDa" id="toFl8p7wzG" role="3l8qDe">
      <node concept="3clFbS" id="toFl8p7wzH" role="2VODD2">
        <node concept="3clFbF" id="toFl8p7yCm" role="3cqZAp">
          <node concept="3cpWs3" id="toFl8p7z9X" role="3clFbG">
            <node concept="Xl_RD" id="toFl8p7zio" role="3uHU7w">
              <property role="Xl_RC" value=" deserialized" />
            </node>
            <node concept="3l8RiF" id="toFl8p7yXc" role="3uHU7B" />
          </node>
        </node>
      </node>
    </node>
    <node concept="1vkv8p" id="toFl8p7$4u" role="1vkuW_">
      <node concept="3clFbS" id="toFl8p7$4v" role="2VODD2">
        <node concept="3clFbF" id="toFl8p7$hT" role="3cqZAp">
          <node concept="Xl_RD" id="toFl8p7$hS" role="3clFbG">
            <property role="Xl_RC" value="default" />
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="312cEu" id="6WBmrsjDS1L">
    <property role="TrG5h" value="PingStorage" />
    <node concept="2tJIrI" id="6WBmrsjDS2J" role="jymVt" />
    <node concept="Wx3nA" id="6WBmrsjDSrB" role="jymVt">
      <property role="TrG5h" value="PINGS" />
      <property role="2dlcS1" value="false" />
      <property role="3TUv4t" value="true" />
      <property role="2dld4O" value="false" />
      <node concept="3uibUv" id="6WBmrsjDSrD" role="1tU5fm">
        <ref role="3uigEE" to="i5cy:~AtomicInteger" resolve="AtomicInteger" />
      </node>
      <node concept="3Tm6S6" id="6WBmrsjDSvI" role="1B3o_S" />
      <node concept="2ShNRf" id="6WBmrsjDSsz" role="33vP2m">
        <node concept="1pGfFk" id="6WBmrsjDSsk" role="2ShVmc">
          <ref role="37wK5l" to="i5cy:~AtomicInteger.&lt;init&gt;(int)" resolve="AtomicInteger" />
          <node concept="3cmrfG" id="6WBmrsjDSt5" role="37wK5m">
            <property role="3cmrfH" value="0" />
          </node>
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="6WBmrsjDStE" role="jymVt" />
    <node concept="2YIFZL" id="6WBmrsjDSzL" role="jymVt">
      <property role="TrG5h" value="reset" />
      <property role="od$2w" value="false" />
      <property role="DiZV1" value="false" />
      <property role="2aFKle" value="false" />
      <node concept="3clFbS" id="6WBmrsjDSzO" role="3clF47">
        <node concept="3clFbF" id="6WBmrsjDS$w" role="3cqZAp">
          <node concept="2OqwBi" id="6WBmrsjDSBN" role="3clFbG">
            <node concept="37vLTw" id="6WBmrsjDS$v" role="2Oq$k0">
              <ref role="3cqZAo" node="6WBmrsjDSrB" resolve="PINGS" />
            </node>
            <node concept="liA8E" id="6WBmrsjDSI5" role="2OqNvi">
              <ref role="37wK5l" to="i5cy:~AtomicInteger.set(int)" resolve="set" />
              <node concept="3cmrfG" id="6WBmrsjDSJh" role="37wK5m">
                <property role="3cmrfH" value="0" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="6WBmrsjDSzg" role="1B3o_S" />
      <node concept="3cqZAl" id="6WBmrsjDSzE" role="3clF45" />
    </node>
    <node concept="2tJIrI" id="6WBmrsjDSKg" role="jymVt" />
    <node concept="2YIFZL" id="6WBmrsjDSL2" role="jymVt">
      <property role="TrG5h" value="ping" />
      <property role="od$2w" value="false" />
      <property role="DiZV1" value="false" />
      <property role="2aFKle" value="false" />
      <node concept="3clFbS" id="6WBmrsjDSL3" role="3clF47">
        <node concept="3clFbF" id="6WBmrsjDSL4" role="3cqZAp">
          <node concept="2OqwBi" id="6WBmrsjDSL5" role="3clFbG">
            <node concept="37vLTw" id="6WBmrsjDSLc" role="2Oq$k0">
              <ref role="3cqZAo" node="6WBmrsjDSrB" resolve="PINGS" />
            </node>
            <node concept="liA8E" id="6WBmrsjDSUR" role="2OqNvi">
              <ref role="37wK5l" to="i5cy:~AtomicInteger.incrementAndGet()" resolve="incrementAndGet" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="6WBmrsjDSL8" role="1B3o_S" />
      <node concept="3cqZAl" id="6WBmrsjDSL9" role="3clF45" />
    </node>
    <node concept="2tJIrI" id="6WBmrsjDT8p" role="jymVt" />
    <node concept="2YIFZL" id="6WBmrsjDT9C" role="jymVt">
      <property role="TrG5h" value="pingCount" />
      <property role="od$2w" value="false" />
      <property role="DiZV1" value="false" />
      <property role="2aFKle" value="false" />
      <node concept="3clFbS" id="6WBmrsjDT9D" role="3clF47">
        <node concept="3clFbF" id="6WBmrsjDT9E" role="3cqZAp">
          <node concept="2OqwBi" id="6WBmrsjDT9F" role="3clFbG">
            <node concept="37vLTw" id="6WBmrsjDT9M" role="2Oq$k0">
              <ref role="3cqZAo" node="6WBmrsjDSrB" resolve="PINGS" />
            </node>
            <node concept="liA8E" id="6WBmrsjDTkQ" role="2OqNvi">
              <ref role="37wK5l" to="i5cy:~AtomicInteger.get()" resolve="get" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="6WBmrsjDT9I" role="1B3o_S" />
      <node concept="10Oyi0" id="6WBmrsjDTlM" role="3clF45" />
    </node>
    <node concept="3Tm1VV" id="6WBmrsjDS1M" role="1B3o_S" />
  </node>
  <node concept="pFx2x" id="6WBmrsjDTHU">
    <property role="TrG5h" value="RH_conflicting2" />
    <node concept="std77" id="6WBmrsjDTHV" role="std7D">
      <node concept="std78" id="6WBmrsjDTIc" role="std7y">
        <property role="svBHv" value="handlerTest" />
      </node>
      <node concept="std78" id="6WBmrsjDUdI" role="std7y">
        <property role="svBHv" value="conflict" />
      </node>
    </node>
    <node concept="pF8on" id="6WBmrsjDTHW" role="pCJbe">
      <node concept="3clFbS" id="6WBmrsjDTHX" role="2VODD2">
        <node concept="3clFbF" id="6WBmrsjDUe3" role="3cqZAp">
          <node concept="2YIFZM" id="6WBmrsjDUeM" role="3clFbG">
            <ref role="37wK5l" node="6WBmrsjDSL2" resolve="ping" />
            <ref role="1Pybhc" node="6WBmrsjDS1L" resolve="PingStorage" />
          </node>
        </node>
        <node concept="3clFbF" id="6WBmrsjDUh3" role="3cqZAp">
          <node concept="2OqwBi" id="6WBmrsjDUkc" role="3clFbG">
            <node concept="pFkrN" id="6WBmrsjDUh1" role="2Oq$k0" />
            <node concept="1W9Qq2" id="6WBmrsjDUmK" role="2OqNvi">
              <property role="1W9R_Y" value="text/plain" />
              <node concept="Xl_RD" id="6WBmrsjDUo$" role="1W9R_W">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="pFx2x" id="6WBmrsjDUB3">
    <property role="TrG5h" value="RH_conflicting1" />
    <node concept="std77" id="6WBmrsjDUB4" role="std7D">
      <node concept="std78" id="6WBmrsjDUB5" role="std7y">
        <property role="svBHv" value="handlerTest" />
      </node>
      <node concept="std78" id="6WBmrsjDUB6" role="std7y">
        <property role="svBHv" value="conflict" />
      </node>
    </node>
    <node concept="pF8on" id="6WBmrsjDUB7" role="pCJbe">
      <node concept="3clFbS" id="6WBmrsjDUB8" role="2VODD2">
        <node concept="3clFbF" id="6WBmrsjDUB9" role="3cqZAp">
          <node concept="2YIFZM" id="6WBmrsjDUBa" role="3clFbG">
            <ref role="1Pybhc" node="6WBmrsjDS1L" resolve="PingStorage" />
            <ref role="37wK5l" node="6WBmrsjDSL2" resolve="ping" />
          </node>
        </node>
        <node concept="3clFbF" id="6WBmrsjDUBb" role="3cqZAp">
          <node concept="2OqwBi" id="6WBmrsjDUBc" role="3clFbG">
            <node concept="pFkrN" id="6WBmrsjDUBd" role="2Oq$k0" />
            <node concept="1W9Qq2" id="6WBmrsjDUBe" role="2OqNvi">
              <property role="1W9R_Y" value="text/plain" />
              <node concept="Xl_RD" id="6WBmrsjDUBf" role="1W9R_W">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="pFx2x" id="30pFmTiplmR">
    <property role="TrG5h" value="RH_POST_only" />
    <node concept="std77" id="30pFmTiplmS" role="std7D">
      <node concept="std78" id="30pFmTiplmT" role="std7y">
        <property role="svBHv" value="handlerTest" />
      </node>
      <node concept="std78" id="30pFmTiplmU" role="std7y">
        <property role="svBHv" value="simplePost" />
      </node>
    </node>
    <node concept="pF8on" id="30pFmTiplmV" role="pCJbe">
      <node concept="3clFbS" id="30pFmTiplmW" role="2VODD2">
        <node concept="3clFbF" id="30pFmTiplmX" role="3cqZAp">
          <node concept="2OqwBi" id="30pFmTiplmY" role="3clFbG">
            <node concept="pFkrN" id="30pFmTiplmZ" role="2Oq$k0" />
            <node concept="1W9Qq2" id="30pFmTipln0" role="2OqNvi">
              <property role="1W9R_Y" value="text/plain" />
              <node concept="Xl_RD" id="30pFmTipln1" role="1W9R_W">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="3e4Hlz" id="30pFmTiplo8" role="3e4HnV" />
  </node>
  <node concept="pFx2x" id="30pFmTipqYx">
    <property role="TrG5h" value="RH_POSTorGET" />
    <node concept="std77" id="30pFmTipqYy" role="std7D">
      <node concept="std78" id="30pFmTipqYz" role="std7y">
        <property role="svBHv" value="handlerTest" />
      </node>
      <node concept="std78" id="30pFmTipqY$" role="std7y">
        <property role="svBHv" value="simplePostGet" />
      </node>
    </node>
    <node concept="pF8on" id="30pFmTipqY_" role="pCJbe">
      <node concept="3clFbS" id="30pFmTipqYA" role="2VODD2">
        <node concept="3clFbF" id="30pFmTipqYB" role="3cqZAp">
          <node concept="2OqwBi" id="30pFmTipqYC" role="3clFbG">
            <node concept="pFkrN" id="30pFmTipqYD" role="2Oq$k0" />
            <node concept="1W9Qq2" id="30pFmTipqYE" role="2OqNvi">
              <property role="1W9R_Y" value="text/plain" />
              <node concept="Xl_RD" id="30pFmTipqYF" role="1W9R_W">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="3e4Hlz" id="30pFmTipqZm" role="3e4HnV" />
    <node concept="3e4HmL" id="30pFmTipqZU" role="3e4HnV" />
  </node>
  <node concept="pFx2x" id="30pFmTir4r6">
    <property role="TrG5h" value="RH_AnyMethod" />
    <node concept="std77" id="30pFmTir4r7" role="std7D">
      <node concept="std78" id="30pFmTir4r8" role="std7y">
        <property role="svBHv" value="handlerTest" />
      </node>
      <node concept="std78" id="30pFmTir4r9" role="std7y">
        <property role="svBHv" value="anyMethod" />
      </node>
    </node>
    <node concept="pF8on" id="30pFmTir4ra" role="pCJbe">
      <node concept="3clFbS" id="30pFmTir4rb" role="2VODD2">
        <node concept="3clFbF" id="30pFmTir4rc" role="3cqZAp">
          <node concept="2OqwBi" id="30pFmTir4rd" role="3clFbG">
            <node concept="pFkrN" id="30pFmTir4re" role="2Oq$k0" />
            <node concept="1W9Qq2" id="30pFmTir4rf" role="2OqNvi">
              <property role="1W9R_Y" value="text/plain" />
              <node concept="Xl_RD" id="30pFmTir4rg" role="1W9R_W">
                <property role="Xl_RC" value="handled" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1yv5mI" id="30pFmTir4t6" role="3e4HnV" />
  </node>
  <node concept="312cEu" id="4RAMNF6FuMf">
    <property role="TrG5h" value="NodeAccessTestFixture" />
    <property role="2HnT6v" value="" />
    <node concept="3Tm1VV" id="4RAMNF6FuMg" role="1B3o_S" />
    <node concept="3uibUv" id="4RAMNF6FuNC" role="EKbjA">
      <ref role="3uigEE" to="wyt6:~AutoCloseable" resolve="AutoCloseable" />
    </node>
    <node concept="312cEg" id="4RAMNF6FuND" role="jymVt">
      <property role="TrG5h" value="myPlatform" />
      <property role="3TUv4t" value="true" />
      <node concept="3uibUv" id="4RAMNF6FuNF" role="1tU5fm">
        <ref role="3uigEE" to="wyuk:~ComponentHost" resolve="ComponentHost" />
      </node>
      <node concept="3Tm6S6" id="4RAMNF6FuNG" role="1B3o_S" />
    </node>
    <node concept="312cEg" id="4RAMNF6FuNH" role="jymVt">
      <property role="TrG5h" value="myRootRepo" />
      <property role="3TUv4t" value="true" />
      <node concept="3uibUv" id="4RAMNF6FuNJ" role="1tU5fm">
        <ref role="3uigEE" to="w1kc:~MPSModuleRepository" resolve="MPSModuleRepository" />
      </node>
      <node concept="3Tm6S6" id="4RAMNF6FuNK" role="1B3o_S" />
    </node>
    <node concept="312cEg" id="4RAMNF6FuNL" role="jymVt">
      <property role="TrG5h" value="myFs" />
      <property role="3TUv4t" value="true" />
      <node concept="3uibUv" id="4RAMNF6FuNN" role="1tU5fm">
        <ref role="3uigEE" to="3ju5:~IFileSystem" resolve="IFileSystem" />
      </node>
      <node concept="3Tm6S6" id="4RAMNF6FuNO" role="1B3o_S" />
    </node>
    <node concept="312cEg" id="4RAMNF6FuNP" role="jymVt">
      <property role="TrG5h" value="myTempDir" />
      <property role="3TUv4t" value="true" />
      <node concept="3uibUv" id="4RAMNF6FuNR" role="1tU5fm">
        <ref role="3uigEE" to="guwi:~File" resolve="File" />
      </node>
      <node concept="3Tm6S6" id="4RAMNF6FuNS" role="1B3o_S" />
    </node>
    <node concept="312cEg" id="4RAMNF6FuNT" role="jymVt">
      <property role="TrG5h" value="myNonProjectOwner" />
      <property role="3TUv4t" value="true" />
      <node concept="3uibUv" id="4RAMNF6FuNV" role="1tU5fm">
        <ref role="3uigEE" to="w1kc:~MPSModuleOwner" resolve="MPSModuleOwner" />
      </node>
      <node concept="2ShNRf" id="4RAMNF6Fvkr" role="33vP2m">
        <node concept="1pGfFk" id="4RAMNF6Fvkt" role="2ShVmc">
          <ref role="37wK5l" to="w1kc:~BaseMPSModuleOwner.&lt;init&gt;()" resolve="BaseMPSModuleOwner" />
        </node>
      </node>
      <node concept="3Tm6S6" id="4RAMNF6FuNX" role="1B3o_S" />
    </node>
    <node concept="312cEg" id="4RAMNF6FuNY" role="jymVt">
      <property role="TrG5h" value="myProjects" />
      <property role="3TUv4t" value="true" />
      <node concept="3uibUv" id="4RAMNF6FuO0" role="1tU5fm">
        <ref role="3uigEE" to="33ny:~List" resolve="List" />
        <node concept="3uibUv" id="4RAMNF6FuO1" role="11_B2D">
          <ref role="3uigEE" node="4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
        </node>
      </node>
      <node concept="2ShNRf" id="4RAMNF6Fvku" role="33vP2m">
        <node concept="1pGfFk" id="4RAMNF6Fvkz" role="2ShVmc">
          <property role="373rjd" value="true" />
          <ref role="37wK5l" to="33ny:~ArrayList.&lt;init&gt;()" resolve="ArrayList" />
          <node concept="3uibUv" id="4RAMNF6Fvk$" role="1pMfVU">
            <ref role="3uigEE" node="4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="4RAMNF6FuO4" role="1B3o_S" />
    </node>
    <node concept="312cEg" id="4RAMNF6FuO5" role="jymVt">
      <property role="TrG5h" value="myNonProjectModules" />
      <property role="3TUv4t" value="true" />
      <node concept="3uibUv" id="4RAMNF6FuO7" role="1tU5fm">
        <ref role="3uigEE" to="33ny:~List" resolve="List" />
        <node concept="3uibUv" id="4RAMNF6FuO8" role="11_B2D">
          <ref role="3uigEE" to="lui2:~SModule" resolve="SModule" />
        </node>
      </node>
      <node concept="2ShNRf" id="4RAMNF6Fvk_" role="33vP2m">
        <node concept="1pGfFk" id="4RAMNF6FvkE" role="2ShVmc">
          <property role="373rjd" value="true" />
          <ref role="37wK5l" to="33ny:~ArrayList.&lt;init&gt;()" resolve="ArrayList" />
          <node concept="3uibUv" id="4RAMNF6FvkF" role="1pMfVU">
            <ref role="3uigEE" to="lui2:~SModule" resolve="SModule" />
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="4RAMNF6FuOb" role="1B3o_S" />
    </node>
    <node concept="312cEg" id="4RAMNF6FuOc" role="jymVt">
      <property role="TrG5h" value="myCounter" />
      <node concept="10Oyi0" id="4RAMNF6FuOe" role="1tU5fm" />
      <node concept="3cmrfG" id="4RAMNF6FuOf" role="33vP2m">
        <property role="3cmrfH" value="0" />
      </node>
      <node concept="3Tm6S6" id="4RAMNF6FuOg" role="1B3o_S" />
    </node>
    <node concept="3clFbW" id="4RAMNF6FuOh" role="jymVt">
      <node concept="3cqZAl" id="4RAMNF6FuOi" role="3clF45" />
      <node concept="37vLTG" id="4RAMNF6FuOj" role="3clF46">
        <property role="TrG5h" value="platform" />
        <node concept="3uibUv" id="4RAMNF6FuOk" role="1tU5fm">
          <ref role="3uigEE" to="wyuk:~ComponentHost" resolve="ComponentHost" />
        </node>
      </node>
      <node concept="3clFbS" id="4RAMNF6FuOl" role="3clF47">
        <node concept="3clFbF" id="4RAMNF6FuOm" role="3cqZAp">
          <node concept="37vLTI" id="4RAMNF6FuOn" role="3clFbG">
            <node concept="37vLTw" id="4RAMNF6FuOo" role="37vLTJ">
              <ref role="3cqZAo" node="4RAMNF6FuND" resolve="myPlatform" />
            </node>
            <node concept="37vLTw" id="4RAMNF6FuOp" role="37vLTx">
              <ref role="3cqZAo" node="4RAMNF6FuOj" resolve="platform" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4RAMNF6FuOq" role="3cqZAp">
          <node concept="37vLTI" id="4RAMNF6FuOr" role="3clFbG">
            <node concept="37vLTw" id="4RAMNF6FuOs" role="37vLTJ">
              <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
            </node>
            <node concept="2OqwBi" id="4RAMNF6Fx3v" role="37vLTx">
              <node concept="37vLTw" id="4RAMNF6FvkI" role="2Oq$k0">
                <ref role="3cqZAo" node="4RAMNF6FuOj" resolve="platform" />
              </node>
              <node concept="liA8E" id="4RAMNF6Fx3w" role="2OqNvi">
                <ref role="37wK5l" to="wyuk:~ComponentHost.findComponent(java.lang.Class)" resolve="findComponent" />
                <node concept="3VsKOn" id="4RAMNF6Fx3x" role="37wK5m">
                  <ref role="3VsUkX" to="w1kc:~MPSModuleRepository" resolve="MPSModuleRepository" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="4RAMNF6FuOx" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FuOw" role="3cpWs9">
            <property role="TrG5h" value="vfsManager" />
            <node concept="3uibUv" id="4RAMNF6FuOy" role="1tU5fm">
              <ref role="3uigEE" to="3ju5:~VFSManager" resolve="VFSManager" />
            </node>
            <node concept="2OqwBi" id="4RAMNF6Fx3F" role="33vP2m">
              <node concept="37vLTw" id="4RAMNF6FvkN" role="2Oq$k0">
                <ref role="3cqZAo" node="4RAMNF6FuOj" resolve="platform" />
              </node>
              <node concept="liA8E" id="4RAMNF6Fx3G" role="2OqNvi">
                <ref role="37wK5l" to="wyuk:~ComponentHost.findComponent(java.lang.Class)" resolve="findComponent" />
                <node concept="3VsKOn" id="4RAMNF6Fx3H" role="37wK5m">
                  <ref role="3VsUkX" to="3ju5:~VFSManager" resolve="VFSManager" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="4RAMNF6FuOA" role="3cqZAp">
          <node concept="3clFbC" id="4RAMNF6FuOB" role="3clFbw">
            <node concept="37vLTw" id="4RAMNF6FuOC" role="3uHU7B">
              <ref role="3cqZAo" node="4RAMNF6FuOw" resolve="vfsManager" />
            </node>
            <node concept="10Nm6u" id="4RAMNF6FuOD" role="3uHU7w" />
          </node>
          <node concept="3clFbS" id="4RAMNF6FuOF" role="3clFbx">
            <node concept="YS8fn" id="4RAMNF6FuOI" role="3cqZAp">
              <node concept="2ShNRf" id="4RAMNF6FvkQ" role="YScLw">
                <node concept="1pGfFk" id="4RAMNF6FvqU" role="2ShVmc">
                  <ref role="37wK5l" to="wyt6:~IllegalStateException.&lt;init&gt;(java.lang.String)" resolve="IllegalStateException" />
                  <node concept="Xl_RD" id="4RAMNF6FvqV" role="37wK5m">
                    <property role="Xl_RC" value="VFSManager component is not available" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4RAMNF6FuOJ" role="3cqZAp">
          <node concept="37vLTI" id="4RAMNF6FuOK" role="3clFbG">
            <node concept="37vLTw" id="4RAMNF6FuOL" role="37vLTJ">
              <ref role="3cqZAo" node="4RAMNF6FuNL" resolve="myFs" />
            </node>
            <node concept="2OqwBi" id="4RAMNF6Fx3R" role="37vLTx">
              <node concept="37vLTw" id="4RAMNF6FvqY" role="2Oq$k0">
                <ref role="3cqZAo" node="4RAMNF6FuOw" resolve="vfsManager" />
              </node>
              <node concept="liA8E" id="4RAMNF6Fx3S" role="2OqNvi">
                <ref role="37wK5l" to="3ju5:~VFSManager.getFileSystem(java.lang.String)" resolve="getFileSystem" />
                <node concept="10M0yZ" id="4RAMNF6Fz9C" role="37wK5m">
                  <ref role="1PxDUh" to="3ju5:~VFSManager" resolve="VFSManager" />
                  <ref role="3cqZAo" to="3ju5:~VFSManager.JAVA_IO_FILE_FS" resolve="JAVA_IO_FILE_FS" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4RAMNF6FuOO" role="3cqZAp">
          <node concept="37vLTI" id="4RAMNF6FuOP" role="3clFbG">
            <node concept="37vLTw" id="4RAMNF6FuOQ" role="37vLTJ">
              <ref role="3cqZAo" node="4RAMNF6FuNP" resolve="myTempDir" />
            </node>
            <node concept="2YIFZM" id="4RAMNF6Fvr3" role="37vLTx">
              <ref role="1Pybhc" to="18ew:~FileUtil" resolve="FileUtil" />
              <ref role="37wK5l" to="18ew:~FileUtil.createTmpDir()" resolve="createTmpDir" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="4RAMNF6FuOS" role="1B3o_S" />
    </node>
    <node concept="3clFb_" id="4RAMNF6FuOT" role="jymVt">
      <property role="TrG5h" value="createProject" />
      <node concept="37vLTG" id="4RAMNF6FuOU" role="3clF46">
        <property role="TrG5h" value="name" />
        <node concept="3uibUv" id="4RAMNF6FuOV" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
      <node concept="37vLTG" id="4RAMNF6FuOW" role="3clF46">
        <property role="TrG5h" value="open" />
        <node concept="10P_77" id="4RAMNF6FuOX" role="1tU5fm" />
      </node>
      <node concept="3clFbS" id="4RAMNF6FuOY" role="3clF47">
        <node concept="3cpWs8" id="4RAMNF6FuP0" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FuOZ" role="3cpWs9">
            <property role="TrG5h" value="project" />
            <node concept="3uibUv" id="4RAMNF6FuP1" role="1tU5fm">
              <ref role="3uigEE" node="4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
            </node>
            <node concept="2ShNRf" id="4RAMNF6Fvr4" role="33vP2m">
              <node concept="1pGfFk" id="4RAMNF6Fvrh" role="2ShVmc">
                <ref role="37wK5l" node="4RAMNF6FuMp" resolve="NodeAccessTestFixture.TestProject" />
                <node concept="37vLTw" id="4RAMNF6Fvri" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FuOU" resolve="name" />
                </node>
                <node concept="37vLTw" id="4RAMNF6Fvrj" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FuND" resolve="myPlatform" />
                </node>
                <node concept="2ShNRf" id="4RAMNF6Fx3U" role="37wK5m">
                  <node concept="1pGfFk" id="4RAMNF6Fysq" role="2ShVmc">
                    <ref role="37wK5l" to="guwi:~File.&lt;init&gt;(java.io.File,java.lang.String)" resolve="File" />
                    <node concept="37vLTw" id="4RAMNF6Fysr" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FuNP" resolve="myTempDir" />
                    </node>
                    <node concept="37vLTw" id="4RAMNF6Fyss" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FuOU" resolve="name" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4RAMNF6FuP8" role="3cqZAp">
          <node concept="2OqwBi" id="4RAMNF6FyuT" role="3clFbG">
            <node concept="37vLTw" id="4RAMNF6Fvrt" role="2Oq$k0">
              <ref role="3cqZAo" node="4RAMNF6FuNY" resolve="myProjects" />
            </node>
            <node concept="liA8E" id="4RAMNF6FyuU" role="2OqNvi">
              <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
              <node concept="37vLTw" id="4RAMNF6FyuV" role="37wK5m">
                <ref role="3cqZAo" node="4RAMNF6FuOZ" resolve="project" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="4RAMNF6FuPb" role="3cqZAp">
          <node concept="37vLTw" id="4RAMNF6FuPc" role="3clFbw">
            <ref role="3cqZAo" node="4RAMNF6FuOW" resolve="open" />
          </node>
          <node concept="3clFbS" id="4RAMNF6FuPe" role="3clFbx">
            <node concept="3clFbF" id="4RAMNF6FuPf" role="3cqZAp">
              <node concept="2OqwBi" id="4RAMNF6Fyvj" role="3clFbG">
                <node concept="37vLTw" id="4RAMNF6Fvry" role="2Oq$k0">
                  <ref role="3cqZAo" node="4RAMNF6FuOZ" resolve="project" />
                </node>
                <node concept="liA8E" id="4RAMNF6Fyvk" role="2OqNvi">
                  <ref role="37wK5l" to="z1c3:~ProjectBase.projectOpened()" resolve="projectOpened" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="4RAMNF6FuPh" role="3cqZAp">
          <node concept="37vLTw" id="4RAMNF6FuPi" role="3cqZAk">
            <ref role="3cqZAo" node="4RAMNF6FuOZ" resolve="project" />
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="4RAMNF6FuPj" role="1B3o_S" />
      <node concept="3uibUv" id="4RAMNF6FuPk" role="3clF45">
        <ref role="3uigEE" node="4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
      </node>
    </node>
    <node concept="3clFb_" id="4RAMNF6FuPl" role="jymVt">
      <property role="TrG5h" value="createProjectSolution" />
      <node concept="37vLTG" id="4RAMNF6FuPm" role="3clF46">
        <property role="TrG5h" value="project" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="4RAMNF6FuPn" role="1tU5fm">
          <ref role="3uigEE" to="z1c3:~ProjectBase" resolve="ProjectBase" />
        </node>
      </node>
      <node concept="37vLTG" id="4RAMNF6FuPo" role="3clF46">
        <property role="TrG5h" value="name" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="4RAMNF6FuPp" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
      <node concept="3clFbS" id="4RAMNF6FuPq" role="3clF47">
        <node concept="3cpWs8" id="4RAMNF6FuPs" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FuPr" role="3cpWs9">
            <property role="3TUv4t" value="true" />
            <property role="TrG5h" value="holder" />
            <node concept="10Q1$e" id="4RAMNF6FuPu" role="1tU5fm">
              <node concept="3uibUv" id="4RAMNF6FuPt" role="10Q1$1">
                <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
              </node>
            </node>
            <node concept="2ShNRf" id="4RAMNF6FuPz" role="33vP2m">
              <node concept="3$_iS1" id="4RAMNF6FuPx" role="2ShVmc">
                <node concept="3$GHV9" id="4RAMNF6FuPy" role="3$GQph">
                  <node concept="3cmrfG" id="4RAMNF6FuPw" role="3$I4v7">
                    <property role="3cmrfH" value="1" />
                  </node>
                </node>
                <node concept="3uibUv" id="4RAMNF6FuPv" role="3$_nBY">
                  <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4RAMNF6FuP$" role="3cqZAp">
          <node concept="2OqwBi" id="4RAMNF6Fza2" role="3clFbG">
            <node concept="2OqwBi" id="4RAMNF6FyvI" role="2Oq$k0">
              <node concept="37vLTw" id="4RAMNF6FvrI" role="2Oq$k0">
                <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
              </node>
              <node concept="liA8E" id="4RAMNF6FyvJ" role="2OqNvi">
                <ref role="37wK5l" to="w1kc:~MPSModuleRepository.getModelAccess()" resolve="getModelAccess" />
              </node>
            </node>
            <node concept="liA8E" id="4RAMNF6Fza3" role="2OqNvi">
              <ref role="37wK5l" to="lui2:~ModelAccess.runWriteAction(java.lang.Runnable)" resolve="runWriteAction" />
              <node concept="2ShNRf" id="4RAMNF6Fza4" role="37wK5m">
                <node concept="YeOm9" id="4RAMNF6Fza5" role="2ShVmc">
                  <node concept="1Y3b0j" id="4RAMNF6Fza6" role="YeSDq">
                    <ref role="1Y3XeK" to="wyt6:~Runnable" resolve="Runnable" />
                    <ref role="37wK5l" to="wyt6:~Object.&lt;init&gt;()" resolve="Object" />
                    <node concept="3clFb_" id="4RAMNF6Fza7" role="jymVt">
                      <property role="TrG5h" value="run" />
                      <node concept="2AHcQZ" id="4RAMNF6Fza8" role="2AJF6D">
                        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                      </node>
                      <node concept="3clFbS" id="4RAMNF6Fza9" role="3clF47">
                        <node concept="3cpWs8" id="4RAMNF6Fzaa" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6Fzab" role="3cpWs9">
                            <property role="TrG5h" value="desc" />
                            <node concept="3uibUv" id="4RAMNF6Fzac" role="1tU5fm">
                              <ref role="3uigEE" to="w0gx:~SolutionDescriptor" resolve="SolutionDescriptor" />
                            </node>
                            <node concept="2ShNRf" id="4RAMNF6Fzad" role="33vP2m">
                              <node concept="1pGfFk" id="4RAMNF6Fzae" role="2ShVmc">
                                <ref role="37wK5l" to="w0gx:~SolutionDescriptor.&lt;init&gt;()" resolve="SolutionDescriptor" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzaf" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6Fzag" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6Fzah" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6Fzab" resolve="desc" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6Fzai" role="2OqNvi">
                              <ref role="37wK5l" to="w0gx:~ModuleDescriptor.setId(jetbrains.mps.project.ModuleId)" resolve="setId" />
                              <node concept="2YIFZM" id="4RAMNF6FziC" role="37wK5m">
                                <ref role="1Pybhc" to="z1c3:~ModuleId" resolve="ModuleId" />
                                <ref role="37wK5l" to="z1c3:~ModuleId.fromString(java.lang.String)" resolve="fromString" />
                                <node concept="2OqwBi" id="4RAMNF6FzoV" role="37wK5m">
                                  <node concept="2YIFZM" id="4RAMNF6FzmF" role="2Oq$k0">
                                    <ref role="1Pybhc" to="33ny:~UUID" resolve="UUID" />
                                    <ref role="37wK5l" to="33ny:~UUID.randomUUID()" resolve="randomUUID" />
                                  </node>
                                  <node concept="liA8E" id="4RAMNF6FzoW" role="2OqNvi">
                                    <ref role="37wK5l" to="33ny:~UUID.toString()" resolve="toString" />
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzam" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6Fzan" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6Fzao" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6Fzab" resolve="desc" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6Fzap" role="2OqNvi">
                              <ref role="37wK5l" to="w0gx:~ModuleDescriptor.setNamespace(java.lang.String)" resolve="setNamespace" />
                              <node concept="3cpWs3" id="4RAMNF6Fzaq" role="37wK5m">
                                <node concept="3cpWs3" id="4RAMNF6Fzar" role="3uHU7B">
                                  <node concept="37vLTw" id="4RAMNF6Fzas" role="3uHU7B">
                                    <ref role="3cqZAo" node="4RAMNF6FuPo" resolve="name" />
                                  </node>
                                  <node concept="Xl_RD" id="4RAMNF6Fzat" role="3uHU7w">
                                    <property role="Xl_RC" value="_" />
                                  </node>
                                </node>
                                <node concept="1eOMI4" id="4RAMNF6Fzau" role="3uHU7w">
                                  <node concept="2$rviw" id="4RAMNF6Fzav" role="1eOMHV">
                                    <node concept="37vLTw" id="4RAMNF6Fzaw" role="2$L3a6">
                                      <ref role="3cqZAo" node="4RAMNF6FuOc" resolve="myCounter" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3cpWs8" id="4RAMNF6Fzax" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6Fzay" role="3cpWs9">
                            <property role="TrG5h" value="descriptorFile" />
                            <node concept="3uibUv" id="4RAMNF6Fzaz" role="1tU5fm">
                              <ref role="3uigEE" to="3ju5:~IFile" resolve="IFile" />
                            </node>
                            <node concept="2OqwBi" id="4RAMNF6F$nR" role="33vP2m">
                              <node concept="37vLTw" id="4RAMNF6Fza_" role="2Oq$k0">
                                <ref role="3cqZAo" node="4RAMNF6FuNL" resolve="myFs" />
                              </node>
                              <node concept="liA8E" id="4RAMNF6F$nS" role="2OqNvi">
                                <ref role="37wK5l" to="3ju5:~IFileSystem.getFile(java.io.File)" resolve="getFile" />
                                <node concept="2ShNRf" id="4RAMNF6F$nT" role="37wK5m">
                                  <node concept="1pGfFk" id="4RAMNF6F$nU" role="2ShVmc">
                                    <ref role="37wK5l" to="guwi:~File.&lt;init&gt;(java.io.File,java.lang.String)" resolve="File" />
                                    <node concept="37vLTw" id="4RAMNF6F$nV" role="37wK5m">
                                      <ref role="3cqZAo" node="4RAMNF6FuNP" resolve="myTempDir" />
                                    </node>
                                    <node concept="3cpWs3" id="4RAMNF6F$nW" role="37wK5m">
                                      <node concept="2OqwBi" id="4RAMNF6F$nX" role="3uHU7B">
                                        <node concept="37vLTw" id="4RAMNF6F$nY" role="2Oq$k0">
                                          <ref role="3cqZAo" node="4RAMNF6Fzab" resolve="desc" />
                                        </node>
                                        <node concept="liA8E" id="4RAMNF6F$nZ" role="2OqNvi">
                                          <ref role="37wK5l" to="w0gx:~ModuleDescriptor.getNamespace()" resolve="getNamespace" />
                                        </node>
                                      </node>
                                      <node concept="Xl_RD" id="4RAMNF6F$o0" role="3uHU7w">
                                        <property role="Xl_RC" value=".msd" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3cpWs8" id="4RAMNF6FzaG" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6FzaH" role="3cpWs9">
                            <property role="TrG5h" value="solution" />
                            <node concept="3uibUv" id="4RAMNF6FzaI" role="1tU5fm">
                              <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                            </node>
                            <node concept="10QFUN" id="4RAMNF6FzaJ" role="33vP2m">
                              <node concept="2OqwBi" id="4RAMNF6FzaK" role="10QFUP">
                                <node concept="2ShNRf" id="4RAMNF6FzaL" role="2Oq$k0">
                                  <node concept="1pGfFk" id="4RAMNF6FzaM" role="2ShVmc">
                                    <ref role="37wK5l" to="w1kc:~ModuleRepositoryFacade.&lt;init&gt;(org.jetbrains.mps.openapi.module.SRepository)" resolve="ModuleRepositoryFacade" />
                                    <node concept="10QFUN" id="4RAMNF6FzaN" role="37wK5m">
                                      <node concept="37vLTw" id="4RAMNF6FzaO" role="10QFUP">
                                        <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
                                      </node>
                                      <node concept="3uibUv" id="4RAMNF6FzaP" role="10QFUM">
                                        <ref role="3uigEE" to="lui2:~SRepository" resolve="SRepository" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                                <node concept="liA8E" id="4RAMNF6FzaQ" role="2OqNvi">
                                  <ref role="37wK5l" to="w1kc:~ModuleRepositoryFacade.instantiate(jetbrains.mps.project.structure.modules.ModuleDescriptor,jetbrains.mps.vfs.IFile)" resolve="instantiate" />
                                  <node concept="37vLTw" id="4RAMNF6FzaR" role="37wK5m">
                                    <ref role="3cqZAo" node="4RAMNF6Fzab" resolve="desc" />
                                  </node>
                                  <node concept="37vLTw" id="4RAMNF6FzaS" role="37wK5m">
                                    <ref role="3cqZAo" node="4RAMNF6Fzay" resolve="descriptorFile" />
                                  </node>
                                </node>
                              </node>
                              <node concept="3uibUv" id="4RAMNF6FzaT" role="10QFUM">
                                <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6FzaU" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6FzaV" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6FzaW" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FuPm" resolve="project" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6FzaX" role="2OqNvi">
                              <ref role="37wK5l" to="z1c3:~ProjectBase.addModule(org.jetbrains.mps.openapi.module.SModule)" resolve="addModule" />
                              <node concept="37vLTw" id="4RAMNF6FzaY" role="37wK5m">
                                <ref role="3cqZAo" node="4RAMNF6FzaH" resolve="solution" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6FzaZ" role="3cqZAp">
                          <node concept="37vLTI" id="4RAMNF6Fzb0" role="3clFbG">
                            <node concept="AH0OO" id="4RAMNF6Fzb1" role="37vLTJ">
                              <node concept="37vLTw" id="4RAMNF6Fzb2" role="AHHXb">
                                <ref role="3cqZAo" node="4RAMNF6FuPr" resolve="holder" />
                              </node>
                              <node concept="3cmrfG" id="4RAMNF6Fzb3" role="AHEQo">
                                <property role="3cmrfH" value="0" />
                              </node>
                            </node>
                            <node concept="37vLTw" id="4RAMNF6Fzb4" role="37vLTx">
                              <ref role="3cqZAo" node="4RAMNF6FzaH" resolve="solution" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3Tm1VV" id="4RAMNF6Fzb5" role="1B3o_S" />
                      <node concept="3cqZAl" id="4RAMNF6Fzb6" role="3clF45" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="4RAMNF6FuQv" role="3cqZAp">
          <node concept="AH0OO" id="4RAMNF6FuQw" role="3cqZAk">
            <node concept="37vLTw" id="4RAMNF6FuQx" role="AHHXb">
              <ref role="3cqZAo" node="4RAMNF6FuPr" resolve="holder" />
            </node>
            <node concept="3cmrfG" id="4RAMNF6FuQy" role="AHEQo">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="4RAMNF6FuQz" role="1B3o_S" />
      <node concept="3uibUv" id="4RAMNF6FuQ$" role="3clF45">
        <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
      </node>
    </node>
    <node concept="3clFb_" id="4RAMNF6FuQ_" role="jymVt">
      <property role="TrG5h" value="attachExistingModule" />
      <node concept="37vLTG" id="4RAMNF6FuQA" role="3clF46">
        <property role="TrG5h" value="project" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="4RAMNF6FuQB" role="1tU5fm">
          <ref role="3uigEE" to="z1c3:~ProjectBase" resolve="ProjectBase" />
        </node>
      </node>
      <node concept="37vLTG" id="4RAMNF6FuQC" role="3clF46">
        <property role="TrG5h" value="module" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="4RAMNF6FuQD" role="1tU5fm">
          <ref role="3uigEE" to="lui2:~SModule" resolve="SModule" />
        </node>
      </node>
      <node concept="3clFbS" id="4RAMNF6FuQE" role="3clF47">
        <node concept="3clFbF" id="4RAMNF6FuQF" role="3cqZAp">
          <node concept="2OqwBi" id="4RAMNF6FzbC" role="3clFbG">
            <node concept="2OqwBi" id="4RAMNF6FyI6" role="2Oq$k0">
              <node concept="37vLTw" id="4RAMNF6FvPR" role="2Oq$k0">
                <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
              </node>
              <node concept="liA8E" id="4RAMNF6FyI7" role="2OqNvi">
                <ref role="37wK5l" to="w1kc:~MPSModuleRepository.getModelAccess()" resolve="getModelAccess" />
              </node>
            </node>
            <node concept="liA8E" id="4RAMNF6FzbD" role="2OqNvi">
              <ref role="37wK5l" to="lui2:~ModelAccess.runWriteAction(java.lang.Runnable)" resolve="runWriteAction" />
              <node concept="2ShNRf" id="4RAMNF6FzbE" role="37wK5m">
                <node concept="YeOm9" id="4RAMNF6FzbF" role="2ShVmc">
                  <node concept="1Y3b0j" id="4RAMNF6FzbG" role="YeSDq">
                    <ref role="1Y3XeK" to="wyt6:~Runnable" resolve="Runnable" />
                    <ref role="37wK5l" to="wyt6:~Object.&lt;init&gt;()" resolve="Object" />
                    <node concept="3clFb_" id="4RAMNF6FzbH" role="jymVt">
                      <property role="TrG5h" value="run" />
                      <node concept="2AHcQZ" id="4RAMNF6FzbI" role="2AJF6D">
                        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                      </node>
                      <node concept="3clFbS" id="4RAMNF6FzbJ" role="3clF47">
                        <node concept="3clFbF" id="4RAMNF6FzbK" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6FzbL" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6FzbM" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FuQA" resolve="project" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6FzbN" role="2OqNvi">
                              <ref role="37wK5l" to="z1c3:~ProjectBase.addModule(org.jetbrains.mps.openapi.module.SModule)" resolve="addModule" />
                              <node concept="37vLTw" id="4RAMNF6FzbO" role="37wK5m">
                                <ref role="3cqZAo" node="4RAMNF6FuQC" resolve="module" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3Tm1VV" id="4RAMNF6FzbP" role="1B3o_S" />
                      <node concept="3cqZAl" id="4RAMNF6FzbQ" role="3clF45" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="4RAMNF6FuQT" role="1B3o_S" />
      <node concept="3cqZAl" id="4RAMNF6FuQU" role="3clF45" />
    </node>
    <node concept="3clFb_" id="4RAMNF6FuQV" role="jymVt">
      <property role="TrG5h" value="createNonProjectSolution" />
      <node concept="37vLTG" id="4RAMNF6FuQW" role="3clF46">
        <property role="TrG5h" value="name" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="4RAMNF6FuQX" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
      <node concept="3clFbS" id="4RAMNF6FuQY" role="3clF47">
        <node concept="3cpWs8" id="4RAMNF6FuR0" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FuQZ" role="3cpWs9">
            <property role="3TUv4t" value="true" />
            <property role="TrG5h" value="holder" />
            <node concept="10Q1$e" id="4RAMNF6FuR2" role="1tU5fm">
              <node concept="3uibUv" id="4RAMNF6FuR1" role="10Q1$1">
                <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
              </node>
            </node>
            <node concept="2ShNRf" id="4RAMNF6FuR7" role="33vP2m">
              <node concept="3$_iS1" id="4RAMNF6FuR5" role="2ShVmc">
                <node concept="3$GHV9" id="4RAMNF6FuR6" role="3$GQph">
                  <node concept="3cmrfG" id="4RAMNF6FuR4" role="3$I4v7">
                    <property role="3cmrfH" value="1" />
                  </node>
                </node>
                <node concept="3uibUv" id="4RAMNF6FuR3" role="3$_nBY">
                  <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4RAMNF6FuR8" role="3cqZAp">
          <node concept="2OqwBi" id="4RAMNF6Fzci" role="3clFbG">
            <node concept="2OqwBi" id="4RAMNF6FyIW" role="2Oq$k0">
              <node concept="37vLTw" id="4RAMNF6FvQc" role="2Oq$k0">
                <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
              </node>
              <node concept="liA8E" id="4RAMNF6FyIX" role="2OqNvi">
                <ref role="37wK5l" to="w1kc:~MPSModuleRepository.getModelAccess()" resolve="getModelAccess" />
              </node>
            </node>
            <node concept="liA8E" id="4RAMNF6Fzcj" role="2OqNvi">
              <ref role="37wK5l" to="lui2:~ModelAccess.runWriteAction(java.lang.Runnable)" resolve="runWriteAction" />
              <node concept="2ShNRf" id="4RAMNF6Fzck" role="37wK5m">
                <node concept="YeOm9" id="4RAMNF6Fzcl" role="2ShVmc">
                  <node concept="1Y3b0j" id="4RAMNF6Fzcm" role="YeSDq">
                    <ref role="1Y3XeK" to="wyt6:~Runnable" resolve="Runnable" />
                    <ref role="37wK5l" to="wyt6:~Object.&lt;init&gt;()" resolve="Object" />
                    <node concept="3clFb_" id="4RAMNF6Fzcn" role="jymVt">
                      <property role="TrG5h" value="run" />
                      <node concept="2AHcQZ" id="4RAMNF6Fzco" role="2AJF6D">
                        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                      </node>
                      <node concept="3clFbS" id="4RAMNF6Fzcp" role="3clF47">
                        <node concept="3cpWs8" id="4RAMNF6Fzcq" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6Fzcr" role="3cpWs9">
                            <property role="TrG5h" value="desc" />
                            <node concept="3uibUv" id="4RAMNF6Fzcs" role="1tU5fm">
                              <ref role="3uigEE" to="w0gx:~SolutionDescriptor" resolve="SolutionDescriptor" />
                            </node>
                            <node concept="2ShNRf" id="4RAMNF6Fzct" role="33vP2m">
                              <node concept="1pGfFk" id="4RAMNF6Fzcu" role="2ShVmc">
                                <ref role="37wK5l" to="w0gx:~SolutionDescriptor.&lt;init&gt;()" resolve="SolutionDescriptor" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzcv" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6Fzcw" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6Fzcx" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6Fzcr" resolve="desc" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6Fzcy" role="2OqNvi">
                              <ref role="37wK5l" to="w0gx:~ModuleDescriptor.setId(jetbrains.mps.project.ModuleId)" resolve="setId" />
                              <node concept="2YIFZM" id="4RAMNF6FziT" role="37wK5m">
                                <ref role="1Pybhc" to="z1c3:~ModuleId" resolve="ModuleId" />
                                <ref role="37wK5l" to="z1c3:~ModuleId.fromString(java.lang.String)" resolve="fromString" />
                                <node concept="2OqwBi" id="4RAMNF6Fzpe" role="37wK5m">
                                  <node concept="2YIFZM" id="4RAMNF6Fznh" role="2Oq$k0">
                                    <ref role="1Pybhc" to="33ny:~UUID" resolve="UUID" />
                                    <ref role="37wK5l" to="33ny:~UUID.randomUUID()" resolve="randomUUID" />
                                  </node>
                                  <node concept="liA8E" id="4RAMNF6Fzpf" role="2OqNvi">
                                    <ref role="37wK5l" to="33ny:~UUID.toString()" resolve="toString" />
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6FzcA" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6FzcB" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6FzcC" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6Fzcr" resolve="desc" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6FzcD" role="2OqNvi">
                              <ref role="37wK5l" to="w0gx:~ModuleDescriptor.setNamespace(java.lang.String)" resolve="setNamespace" />
                              <node concept="3cpWs3" id="4RAMNF6FzcE" role="37wK5m">
                                <node concept="3cpWs3" id="4RAMNF6FzcF" role="3uHU7B">
                                  <node concept="37vLTw" id="4RAMNF6FzcG" role="3uHU7B">
                                    <ref role="3cqZAo" node="4RAMNF6FuQW" resolve="name" />
                                  </node>
                                  <node concept="Xl_RD" id="4RAMNF6FzcH" role="3uHU7w">
                                    <property role="Xl_RC" value="_" />
                                  </node>
                                </node>
                                <node concept="1eOMI4" id="4RAMNF6FzcI" role="3uHU7w">
                                  <node concept="2$rviw" id="4RAMNF6FzcJ" role="1eOMHV">
                                    <node concept="37vLTw" id="4RAMNF6FzcK" role="2$L3a6">
                                      <ref role="3cqZAo" node="4RAMNF6FuOc" resolve="myCounter" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3cpWs8" id="4RAMNF6FzcL" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6FzcM" role="3cpWs9">
                            <property role="TrG5h" value="descriptorFile" />
                            <node concept="3uibUv" id="4RAMNF6FzcN" role="1tU5fm">
                              <ref role="3uigEE" to="3ju5:~IFile" resolve="IFile" />
                            </node>
                            <node concept="2OqwBi" id="4RAMNF6F$oh" role="33vP2m">
                              <node concept="37vLTw" id="4RAMNF6FzcP" role="2Oq$k0">
                                <ref role="3cqZAo" node="4RAMNF6FuNL" resolve="myFs" />
                              </node>
                              <node concept="liA8E" id="4RAMNF6F$oi" role="2OqNvi">
                                <ref role="37wK5l" to="3ju5:~IFileSystem.getFile(java.io.File)" resolve="getFile" />
                                <node concept="2ShNRf" id="4RAMNF6F$oj" role="37wK5m">
                                  <node concept="1pGfFk" id="4RAMNF6F$ok" role="2ShVmc">
                                    <ref role="37wK5l" to="guwi:~File.&lt;init&gt;(java.io.File,java.lang.String)" resolve="File" />
                                    <node concept="37vLTw" id="4RAMNF6F$ol" role="37wK5m">
                                      <ref role="3cqZAo" node="4RAMNF6FuNP" resolve="myTempDir" />
                                    </node>
                                    <node concept="3cpWs3" id="4RAMNF6F$om" role="37wK5m">
                                      <node concept="2OqwBi" id="4RAMNF6F$on" role="3uHU7B">
                                        <node concept="37vLTw" id="4RAMNF6F$oo" role="2Oq$k0">
                                          <ref role="3cqZAo" node="4RAMNF6Fzcr" resolve="desc" />
                                        </node>
                                        <node concept="liA8E" id="4RAMNF6F$op" role="2OqNvi">
                                          <ref role="37wK5l" to="w0gx:~ModuleDescriptor.getNamespace()" resolve="getNamespace" />
                                        </node>
                                      </node>
                                      <node concept="Xl_RD" id="4RAMNF6F$oq" role="3uHU7w">
                                        <property role="Xl_RC" value=".msd" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3cpWs8" id="4RAMNF6FzcW" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6FzcX" role="3cpWs9">
                            <property role="TrG5h" value="solution" />
                            <node concept="3uibUv" id="4RAMNF6FzcY" role="1tU5fm">
                              <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                            </node>
                            <node concept="10QFUN" id="4RAMNF6FzcZ" role="33vP2m">
                              <node concept="2OqwBi" id="4RAMNF6Fzd0" role="10QFUP">
                                <node concept="2ShNRf" id="4RAMNF6Fzd1" role="2Oq$k0">
                                  <node concept="1pGfFk" id="4RAMNF6Fzd2" role="2ShVmc">
                                    <ref role="37wK5l" to="w1kc:~ModuleRepositoryFacade.&lt;init&gt;(org.jetbrains.mps.openapi.module.SRepository)" resolve="ModuleRepositoryFacade" />
                                    <node concept="10QFUN" id="4RAMNF6Fzd3" role="37wK5m">
                                      <node concept="37vLTw" id="4RAMNF6Fzd4" role="10QFUP">
                                        <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
                                      </node>
                                      <node concept="3uibUv" id="4RAMNF6Fzd5" role="10QFUM">
                                        <ref role="3uigEE" to="lui2:~SRepository" resolve="SRepository" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                                <node concept="liA8E" id="4RAMNF6Fzd6" role="2OqNvi">
                                  <ref role="37wK5l" to="w1kc:~ModuleRepositoryFacade.instantiate(jetbrains.mps.project.structure.modules.ModuleDescriptor,jetbrains.mps.vfs.IFile)" resolve="instantiate" />
                                  <node concept="37vLTw" id="4RAMNF6Fzd7" role="37wK5m">
                                    <ref role="3cqZAo" node="4RAMNF6Fzcr" resolve="desc" />
                                  </node>
                                  <node concept="37vLTw" id="4RAMNF6Fzd8" role="37wK5m">
                                    <ref role="3cqZAo" node="4RAMNF6FzcM" resolve="descriptorFile" />
                                  </node>
                                </node>
                              </node>
                              <node concept="3uibUv" id="4RAMNF6Fzd9" role="10QFUM">
                                <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzda" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6F$oH" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6Fzdc" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6F$oI" role="2OqNvi">
                              <ref role="37wK5l" to="w1kc:~MPSModuleRepository.registerModule(org.jetbrains.mps.openapi.module.SModule,jetbrains.mps.smodel.MPSModuleOwner)" resolve="registerModule" />
                              <node concept="37vLTw" id="4RAMNF6F$oJ" role="37wK5m">
                                <ref role="3cqZAo" node="4RAMNF6FzcX" resolve="solution" />
                              </node>
                              <node concept="37vLTw" id="4RAMNF6F$oK" role="37wK5m">
                                <ref role="3cqZAo" node="4RAMNF6FuNT" resolve="myNonProjectOwner" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzdf" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6F$rd" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6Fzdh" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FuO5" resolve="myNonProjectModules" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6F$re" role="2OqNvi">
                              <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
                              <node concept="37vLTw" id="4RAMNF6F$rf" role="37wK5m">
                                <ref role="3cqZAo" node="4RAMNF6FzcX" resolve="solution" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzdj" role="3cqZAp">
                          <node concept="37vLTI" id="4RAMNF6Fzdk" role="3clFbG">
                            <node concept="AH0OO" id="4RAMNF6Fzdl" role="37vLTJ">
                              <node concept="37vLTw" id="4RAMNF6Fzdm" role="AHHXb">
                                <ref role="3cqZAo" node="4RAMNF6FuQZ" resolve="holder" />
                              </node>
                              <node concept="3cmrfG" id="4RAMNF6Fzdn" role="AHEQo">
                                <property role="3cmrfH" value="0" />
                              </node>
                            </node>
                            <node concept="37vLTw" id="4RAMNF6Fzdo" role="37vLTx">
                              <ref role="3cqZAo" node="4RAMNF6FzcX" resolve="solution" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3Tm1VV" id="4RAMNF6Fzdp" role="1B3o_S" />
                      <node concept="3cqZAl" id="4RAMNF6Fzdq" role="3clF45" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="4RAMNF6FuS7" role="3cqZAp">
          <node concept="AH0OO" id="4RAMNF6FuS8" role="3cqZAk">
            <node concept="37vLTw" id="4RAMNF6FuS9" role="AHHXb">
              <ref role="3cqZAo" node="4RAMNF6FuQZ" resolve="holder" />
            </node>
            <node concept="3cmrfG" id="4RAMNF6FuSa" role="AHEQo">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="4RAMNF6FuSb" role="1B3o_S" />
      <node concept="3uibUv" id="4RAMNF6FuSc" role="3clF45">
        <ref role="3uigEE" to="z1c3:~Solution" resolve="Solution" />
      </node>
    </node>
    <node concept="3clFb_" id="4RAMNF6FuSd" role="jymVt">
      <property role="TrG5h" value="createLanguageWithOwnedGenerator" />
      <node concept="37vLTG" id="4RAMNF6FuSe" role="3clF46">
        <property role="TrG5h" value="project" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="4RAMNF6FuSf" role="1tU5fm">
          <ref role="3uigEE" to="z1c3:~ProjectBase" resolve="ProjectBase" />
        </node>
      </node>
      <node concept="37vLTG" id="4RAMNF6FuSg" role="3clF46">
        <property role="TrG5h" value="langName" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="4RAMNF6FuSh" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
      <node concept="3clFbS" id="4RAMNF6FuSi" role="3clF47">
        <node concept="3cpWs8" id="4RAMNF6FuSk" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FuSj" role="3cpWs9">
            <property role="3TUv4t" value="true" />
            <property role="TrG5h" value="holder" />
            <node concept="10Q1$e" id="4RAMNF6FuSm" role="1tU5fm">
              <node concept="3uibUv" id="4RAMNF6FuSl" role="10Q1$1">
                <ref role="3uigEE" to="w1kc:~Generator" resolve="Generator" />
              </node>
            </node>
            <node concept="2ShNRf" id="4RAMNF6FuSr" role="33vP2m">
              <node concept="3$_iS1" id="4RAMNF6FuSp" role="2ShVmc">
                <node concept="3$GHV9" id="4RAMNF6FuSq" role="3$GQph">
                  <node concept="3cmrfG" id="4RAMNF6FuSo" role="3$I4v7">
                    <property role="3cmrfH" value="1" />
                  </node>
                </node>
                <node concept="3uibUv" id="4RAMNF6FuSn" role="3$_nBY">
                  <ref role="3uigEE" to="w1kc:~Generator" resolve="Generator" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4RAMNF6FuSs" role="3cqZAp">
          <node concept="2OqwBi" id="4RAMNF6Fze2" role="3clFbG">
            <node concept="2OqwBi" id="4RAMNF6FyLF" role="2Oq$k0">
              <node concept="37vLTw" id="4RAMNF6FvRS" role="2Oq$k0">
                <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
              </node>
              <node concept="liA8E" id="4RAMNF6FyLG" role="2OqNvi">
                <ref role="37wK5l" to="w1kc:~MPSModuleRepository.getModelAccess()" resolve="getModelAccess" />
              </node>
            </node>
            <node concept="liA8E" id="4RAMNF6Fze3" role="2OqNvi">
              <ref role="37wK5l" to="lui2:~ModelAccess.runWriteAction(java.lang.Runnable)" resolve="runWriteAction" />
              <node concept="2ShNRf" id="4RAMNF6Fze4" role="37wK5m">
                <node concept="YeOm9" id="4RAMNF6Fze5" role="2ShVmc">
                  <node concept="1Y3b0j" id="4RAMNF6Fze6" role="YeSDq">
                    <ref role="1Y3XeK" to="wyt6:~Runnable" resolve="Runnable" />
                    <ref role="37wK5l" to="wyt6:~Object.&lt;init&gt;()" resolve="Object" />
                    <node concept="3clFb_" id="4RAMNF6Fze7" role="jymVt">
                      <property role="TrG5h" value="run" />
                      <node concept="2AHcQZ" id="4RAMNF6Fze8" role="2AJF6D">
                        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                      </node>
                      <node concept="3clFbS" id="4RAMNF6Fze9" role="3clF47">
                        <node concept="3cpWs8" id="4RAMNF6Fzea" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6Fzeb" role="3cpWs9">
                            <property role="TrG5h" value="facade" />
                            <node concept="3uibUv" id="4RAMNF6Fzec" role="1tU5fm">
                              <ref role="3uigEE" to="w1kc:~ModuleRepositoryFacade" resolve="ModuleRepositoryFacade" />
                            </node>
                            <node concept="2ShNRf" id="4RAMNF6Fzed" role="33vP2m">
                              <node concept="1pGfFk" id="4RAMNF6Fzee" role="2ShVmc">
                                <ref role="37wK5l" to="w1kc:~ModuleRepositoryFacade.&lt;init&gt;(org.jetbrains.mps.openapi.module.SRepository)" resolve="ModuleRepositoryFacade" />
                                <node concept="10QFUN" id="4RAMNF6Fzef" role="37wK5m">
                                  <node concept="37vLTw" id="4RAMNF6Fzeg" role="10QFUP">
                                    <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
                                  </node>
                                  <node concept="3uibUv" id="4RAMNF6Fzeh" role="10QFUM">
                                    <ref role="3uigEE" to="lui2:~SRepository" resolve="SRepository" />
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3cpWs8" id="4RAMNF6Fzei" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6Fzej" role="3cpWs9">
                            <property role="TrG5h" value="uniqueLangName" />
                            <node concept="3uibUv" id="4RAMNF6Fzek" role="1tU5fm">
                              <ref role="3uigEE" to="wyt6:~String" resolve="String" />
                            </node>
                            <node concept="3cpWs3" id="4RAMNF6Fzel" role="33vP2m">
                              <node concept="3cpWs3" id="4RAMNF6Fzem" role="3uHU7B">
                                <node concept="37vLTw" id="4RAMNF6Fzen" role="3uHU7B">
                                  <ref role="3cqZAo" node="4RAMNF6FuSg" resolve="langName" />
                                </node>
                                <node concept="Xl_RD" id="4RAMNF6Fzeo" role="3uHU7w">
                                  <property role="Xl_RC" value="_" />
                                </node>
                              </node>
                              <node concept="1eOMI4" id="4RAMNF6Fzep" role="3uHU7w">
                                <node concept="2$rviw" id="4RAMNF6Fzeq" role="1eOMHV">
                                  <node concept="37vLTw" id="4RAMNF6Fzer" role="2$L3a6">
                                    <ref role="3cqZAo" node="4RAMNF6FuOc" resolve="myCounter" />
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3cpWs8" id="4RAMNF6Fzes" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6Fzet" role="3cpWs9">
                            <property role="TrG5h" value="langDesc" />
                            <node concept="3uibUv" id="4RAMNF6Fzeu" role="1tU5fm">
                              <ref role="3uigEE" to="w0gx:~LanguageDescriptor" resolve="LanguageDescriptor" />
                            </node>
                            <node concept="2ShNRf" id="4RAMNF6Fzev" role="33vP2m">
                              <node concept="1pGfFk" id="4RAMNF6Fzew" role="2ShVmc">
                                <ref role="37wK5l" to="w0gx:~LanguageDescriptor.&lt;init&gt;()" resolve="LanguageDescriptor" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzex" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6Fzey" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6Fzez" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6Fzet" resolve="langDesc" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6Fze$" role="2OqNvi">
                              <ref role="37wK5l" to="w0gx:~ModuleDescriptor.setId(jetbrains.mps.project.ModuleId)" resolve="setId" />
                              <node concept="2YIFZM" id="4RAMNF6Fzji" role="37wK5m">
                                <ref role="1Pybhc" to="z1c3:~ModuleId" resolve="ModuleId" />
                                <ref role="37wK5l" to="z1c3:~ModuleId.fromString(java.lang.String)" resolve="fromString" />
                                <node concept="2OqwBi" id="4RAMNF6FzpD" role="37wK5m">
                                  <node concept="2YIFZM" id="4RAMNF6FznZ" role="2Oq$k0">
                                    <ref role="1Pybhc" to="33ny:~UUID" resolve="UUID" />
                                    <ref role="37wK5l" to="33ny:~UUID.randomUUID()" resolve="randomUUID" />
                                  </node>
                                  <node concept="liA8E" id="4RAMNF6FzpE" role="2OqNvi">
                                    <ref role="37wK5l" to="33ny:~UUID.toString()" resolve="toString" />
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6FzeC" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6FzeD" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6FzeE" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6Fzet" resolve="langDesc" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6FzeF" role="2OqNvi">
                              <ref role="37wK5l" to="w0gx:~ModuleDescriptor.setNamespace(java.lang.String)" resolve="setNamespace" />
                              <node concept="37vLTw" id="4RAMNF6FzeG" role="37wK5m">
                                <ref role="3cqZAo" node="4RAMNF6Fzej" resolve="uniqueLangName" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3cpWs8" id="4RAMNF6FzeH" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6FzeI" role="3cpWs9">
                            <property role="TrG5h" value="genDesc" />
                            <node concept="3uibUv" id="4RAMNF6FzeJ" role="1tU5fm">
                              <ref role="3uigEE" to="w0gx:~GeneratorDescriptor" resolve="GeneratorDescriptor" />
                            </node>
                            <node concept="2ShNRf" id="4RAMNF6FzeK" role="33vP2m">
                              <node concept="1pGfFk" id="4RAMNF6FzeL" role="2ShVmc">
                                <ref role="37wK5l" to="w0gx:~GeneratorDescriptor.&lt;init&gt;()" resolve="GeneratorDescriptor" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6FzeM" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6FzeN" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6FzeO" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FzeI" resolve="genDesc" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6FzeP" role="2OqNvi">
                              <ref role="37wK5l" to="w0gx:~ModuleDescriptor.setId(jetbrains.mps.project.ModuleId)" resolve="setId" />
                              <node concept="2YIFZM" id="4RAMNF6Fzjp" role="37wK5m">
                                <ref role="1Pybhc" to="z1c3:~ModuleId" resolve="ModuleId" />
                                <ref role="37wK5l" to="z1c3:~ModuleId.fromString(java.lang.String)" resolve="fromString" />
                                <node concept="2OqwBi" id="4RAMNF6FzpS" role="37wK5m">
                                  <node concept="2YIFZM" id="4RAMNF6Fzoc" role="2Oq$k0">
                                    <ref role="1Pybhc" to="33ny:~UUID" resolve="UUID" />
                                    <ref role="37wK5l" to="33ny:~UUID.randomUUID()" resolve="randomUUID" />
                                  </node>
                                  <node concept="liA8E" id="4RAMNF6FzpT" role="2OqNvi">
                                    <ref role="37wK5l" to="33ny:~UUID.toString()" resolve="toString" />
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6FzeT" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6FzeU" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6FzeV" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FzeI" resolve="genDesc" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6FzeW" role="2OqNvi">
                              <ref role="37wK5l" to="w0gx:~ModuleDescriptor.setNamespace(java.lang.String)" resolve="setNamespace" />
                              <node concept="3cpWs3" id="4RAMNF6FzeX" role="37wK5m">
                                <node concept="37vLTw" id="4RAMNF6FzeY" role="3uHU7B">
                                  <ref role="3cqZAo" node="4RAMNF6Fzej" resolve="uniqueLangName" />
                                </node>
                                <node concept="Xl_RD" id="4RAMNF6FzeZ" role="3uHU7w">
                                  <property role="Xl_RC" value="#gen" />
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzf0" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6Fzf1" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6Fzf2" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FzeI" resolve="genDesc" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6Fzf3" role="2OqNvi">
                              <ref role="37wK5l" to="w0gx:~GeneratorDescriptor.setSourceLanguage(org.jetbrains.mps.openapi.module.SModuleReference)" resolve="setSourceLanguage" />
                              <node concept="2OqwBi" id="4RAMNF6Fzow" role="37wK5m">
                                <node concept="37vLTw" id="4RAMNF6Fzjw" role="2Oq$k0">
                                  <ref role="3cqZAo" node="4RAMNF6Fzet" resolve="langDesc" />
                                </node>
                                <node concept="liA8E" id="4RAMNF6Fzox" role="2OqNvi">
                                  <ref role="37wK5l" to="w0gx:~ModuleDescriptor.getModuleReference()" resolve="getModuleReference" />
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzf5" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6Fzf6" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6Fzf7" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FzeI" resolve="genDesc" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6Fzf8" role="2OqNvi">
                              <ref role="37wK5l" to="w0gx:~GeneratorDescriptor.standaloneModule(boolean)" resolve="standaloneModule" />
                              <node concept="3clFbT" id="4RAMNF6Fzf9" role="37wK5m" />
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzfa" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6Fzmg" role="3clFbG">
                            <node concept="2OqwBi" id="4RAMNF6Fzfc" role="2Oq$k0">
                              <node concept="37vLTw" id="4RAMNF6Fzfd" role="2Oq$k0">
                                <ref role="3cqZAo" node="4RAMNF6Fzet" resolve="langDesc" />
                              </node>
                              <node concept="liA8E" id="4RAMNF6Fzfe" role="2OqNvi">
                                <ref role="37wK5l" to="w0gx:~LanguageDescriptor.getGenerators()" resolve="getGenerators" />
                              </node>
                            </node>
                            <node concept="liA8E" id="4RAMNF6Fzmh" role="2OqNvi">
                              <ref role="37wK5l" to="33ny:~List.add(java.lang.Object)" resolve="add" />
                              <node concept="37vLTw" id="4RAMNF6Fzmi" role="37wK5m">
                                <ref role="3cqZAo" node="4RAMNF6FzeI" resolve="genDesc" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3cpWs8" id="4RAMNF6Fzfg" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6Fzfh" role="3cpWs9">
                            <property role="TrG5h" value="langFile" />
                            <node concept="3uibUv" id="4RAMNF6Fzfi" role="1tU5fm">
                              <ref role="3uigEE" to="3ju5:~IFile" resolve="IFile" />
                            </node>
                            <node concept="2OqwBi" id="4RAMNF6F$rw" role="33vP2m">
                              <node concept="37vLTw" id="4RAMNF6Fzfk" role="2Oq$k0">
                                <ref role="3cqZAo" node="4RAMNF6FuNL" resolve="myFs" />
                              </node>
                              <node concept="liA8E" id="4RAMNF6F$rx" role="2OqNvi">
                                <ref role="37wK5l" to="3ju5:~IFileSystem.getFile(java.io.File)" resolve="getFile" />
                                <node concept="2ShNRf" id="4RAMNF6F$ry" role="37wK5m">
                                  <node concept="1pGfFk" id="4RAMNF6F$rz" role="2ShVmc">
                                    <ref role="37wK5l" to="guwi:~File.&lt;init&gt;(java.io.File,java.lang.String)" resolve="File" />
                                    <node concept="37vLTw" id="4RAMNF6F$r$" role="37wK5m">
                                      <ref role="3cqZAo" node="4RAMNF6FuNP" resolve="myTempDir" />
                                    </node>
                                    <node concept="3cpWs3" id="4RAMNF6F$r_" role="37wK5m">
                                      <node concept="37vLTw" id="4RAMNF6F$rA" role="3uHU7B">
                                        <ref role="3cqZAo" node="4RAMNF6Fzej" resolve="uniqueLangName" />
                                      </node>
                                      <node concept="Xl_RD" id="4RAMNF6F$rB" role="3uHU7w">
                                        <property role="Xl_RC" value=".mpl" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3cpWs8" id="4RAMNF6Fzfr" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6Fzfs" role="3cpWs9">
                            <property role="TrG5h" value="language" />
                            <node concept="3uibUv" id="4RAMNF6Fzft" role="1tU5fm">
                              <ref role="3uigEE" to="w1kc:~Language" resolve="Language" />
                            </node>
                            <node concept="10QFUN" id="4RAMNF6Fzfu" role="33vP2m">
                              <node concept="2OqwBi" id="4RAMNF6Fzfv" role="10QFUP">
                                <node concept="37vLTw" id="4RAMNF6Fzfw" role="2Oq$k0">
                                  <ref role="3cqZAo" node="4RAMNF6Fzeb" resolve="facade" />
                                </node>
                                <node concept="liA8E" id="4RAMNF6Fzfx" role="2OqNvi">
                                  <ref role="37wK5l" to="w1kc:~ModuleRepositoryFacade.instantiate(jetbrains.mps.project.structure.modules.ModuleDescriptor,jetbrains.mps.vfs.IFile)" resolve="instantiate" />
                                  <node concept="37vLTw" id="4RAMNF6Fzfy" role="37wK5m">
                                    <ref role="3cqZAo" node="4RAMNF6Fzet" resolve="langDesc" />
                                  </node>
                                  <node concept="37vLTw" id="4RAMNF6Fzfz" role="37wK5m">
                                    <ref role="3cqZAo" node="4RAMNF6Fzfh" resolve="langFile" />
                                  </node>
                                </node>
                              </node>
                              <node concept="3uibUv" id="4RAMNF6Fzf$" role="10QFUM">
                                <ref role="3uigEE" to="w1kc:~Language" resolve="Language" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzf_" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6FzfA" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6FzfB" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FuSe" resolve="project" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6FzfC" role="2OqNvi">
                              <ref role="37wK5l" to="z1c3:~ProjectBase.addModule(org.jetbrains.mps.openapi.module.SModule)" resolve="addModule" />
                              <node concept="37vLTw" id="4RAMNF6FzfD" role="37wK5m">
                                <ref role="3cqZAo" node="4RAMNF6Fzfs" resolve="language" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3cpWs8" id="4RAMNF6FzfE" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6FzfF" role="3cpWs9">
                            <property role="TrG5h" value="generator" />
                            <node concept="3uibUv" id="4RAMNF6FzfG" role="1tU5fm">
                              <ref role="3uigEE" to="w1kc:~Generator" resolve="Generator" />
                            </node>
                            <node concept="10QFUN" id="4RAMNF6FzfH" role="33vP2m">
                              <node concept="2OqwBi" id="4RAMNF6FzfI" role="10QFUP">
                                <node concept="37vLTw" id="4RAMNF6FzfJ" role="2Oq$k0">
                                  <ref role="3cqZAo" node="4RAMNF6Fzeb" resolve="facade" />
                                </node>
                                <node concept="liA8E" id="4RAMNF6FzfK" role="2OqNvi">
                                  <ref role="37wK5l" to="w1kc:~ModuleRepositoryFacade.instantiate(jetbrains.mps.project.structure.modules.ModuleDescriptor,jetbrains.mps.vfs.IFile)" resolve="instantiate" />
                                  <node concept="37vLTw" id="4RAMNF6FzfL" role="37wK5m">
                                    <ref role="3cqZAo" node="4RAMNF6FzeI" resolve="genDesc" />
                                  </node>
                                  <node concept="37vLTw" id="4RAMNF6FzfM" role="37wK5m">
                                    <ref role="3cqZAo" node="4RAMNF6Fzfh" resolve="langFile" />
                                  </node>
                                </node>
                              </node>
                              <node concept="3uibUv" id="4RAMNF6FzfN" role="10QFUM">
                                <ref role="3uigEE" to="w1kc:~Generator" resolve="Generator" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6FzfO" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6FzfP" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6FzfQ" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FuSe" resolve="project" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6FzfR" role="2OqNvi">
                              <ref role="37wK5l" to="z1c3:~ProjectBase.addModule(org.jetbrains.mps.openapi.module.SModule)" resolve="addModule" />
                              <node concept="37vLTw" id="4RAMNF6FzfS" role="37wK5m">
                                <ref role="3cqZAo" node="4RAMNF6FzfF" resolve="generator" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6FzfT" role="3cqZAp">
                          <node concept="37vLTI" id="4RAMNF6FzfU" role="3clFbG">
                            <node concept="AH0OO" id="4RAMNF6FzfV" role="37vLTJ">
                              <node concept="37vLTw" id="4RAMNF6FzfW" role="AHHXb">
                                <ref role="3cqZAo" node="4RAMNF6FuSj" resolve="holder" />
                              </node>
                              <node concept="3cmrfG" id="4RAMNF6FzfX" role="AHEQo">
                                <property role="3cmrfH" value="0" />
                              </node>
                            </node>
                            <node concept="37vLTw" id="4RAMNF6FzfY" role="37vLTx">
                              <ref role="3cqZAo" node="4RAMNF6FzfF" resolve="generator" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3Tm1VV" id="4RAMNF6FzfZ" role="1B3o_S" />
                      <node concept="3cqZAl" id="4RAMNF6Fzg0" role="3clF45" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="4RAMNF6FuU1" role="3cqZAp">
          <node concept="AH0OO" id="4RAMNF6FuU2" role="3cqZAk">
            <node concept="37vLTw" id="4RAMNF6FuU3" role="AHHXb">
              <ref role="3cqZAo" node="4RAMNF6FuSj" resolve="holder" />
            </node>
            <node concept="3cmrfG" id="4RAMNF6FuU4" role="AHEQo">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="4RAMNF6FuU5" role="1B3o_S" />
      <node concept="3uibUv" id="4RAMNF6FuU6" role="3clF45">
        <ref role="3uigEE" to="w1kc:~Generator" resolve="Generator" />
      </node>
    </node>
    <node concept="3clFb_" id="4RAMNF6FuU7" role="jymVt">
      <property role="TrG5h" value="registerModel" />
      <node concept="37vLTG" id="4RAMNF6FuU8" role="3clF46">
        <property role="TrG5h" value="module" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="4RAMNF6FuU9" role="1tU5fm">
          <ref role="3uigEE" to="z1c3:~AbstractModule" resolve="AbstractModule" />
        </node>
      </node>
      <node concept="37vLTG" id="4RAMNF6FuUa" role="3clF46">
        <property role="TrG5h" value="modelId" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="4RAMNF6FuUb" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SModelId" resolve="SModelId" />
        </node>
      </node>
      <node concept="37vLTG" id="4RAMNF6FuUc" role="3clF46">
        <property role="TrG5h" value="modelName" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="4RAMNF6FuUd" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
      </node>
      <node concept="3clFbS" id="4RAMNF6FuUe" role="3clF47">
        <node concept="3cpWs8" id="4RAMNF6FuUg" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FuUf" role="3cpWs9">
            <property role="3TUv4t" value="true" />
            <property role="TrG5h" value="modelRef" />
            <node concept="3uibUv" id="4RAMNF6FuUh" role="1tU5fm">
              <ref role="3uigEE" to="w1kc:~SModelReference" resolve="SModelReference" />
            </node>
            <node concept="2ShNRf" id="4RAMNF6FwVa" role="33vP2m">
              <node concept="1pGfFk" id="4RAMNF6FwVs" role="2ShVmc">
                <ref role="37wK5l" to="w1kc:~SModelReference.&lt;init&gt;(org.jetbrains.mps.openapi.module.SModuleReference,org.jetbrains.mps.openapi.model.SModelId,org.jetbrains.mps.openapi.model.SModelName)" resolve="SModelReference" />
                <node concept="2OqwBi" id="4RAMNF6Fzgr" role="37wK5m">
                  <node concept="37vLTw" id="4RAMNF6FyQe" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FuU8" resolve="module" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6Fzgs" role="2OqNvi">
                    <ref role="37wK5l" to="z1c3:~AbstractModule.getModuleReference()" resolve="getModuleReference" />
                  </node>
                </node>
                <node concept="37vLTw" id="4RAMNF6FwVu" role="37wK5m">
                  <ref role="3cqZAo" node="4RAMNF6FuUa" resolve="modelId" />
                </node>
                <node concept="2ShNRf" id="4RAMNF6FyQg" role="37wK5m">
                  <node concept="1pGfFk" id="4RAMNF6FyTu" role="2ShVmc">
                    <ref role="37wK5l" to="mhbf:~SModelName.&lt;init&gt;(java.lang.String)" resolve="SModelName" />
                    <node concept="37vLTw" id="4RAMNF6FyTv" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FuUc" resolve="modelName" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4RAMNF6FuUn" role="3cqZAp">
          <node concept="2OqwBi" id="4RAMNF6FzgQ" role="3clFbG">
            <node concept="2OqwBi" id="4RAMNF6FyTT" role="2Oq$k0">
              <node concept="37vLTw" id="4RAMNF6FwVF" role="2Oq$k0">
                <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
              </node>
              <node concept="liA8E" id="4RAMNF6FyTU" role="2OqNvi">
                <ref role="37wK5l" to="w1kc:~MPSModuleRepository.getModelAccess()" resolve="getModelAccess" />
              </node>
            </node>
            <node concept="liA8E" id="4RAMNF6FzgR" role="2OqNvi">
              <ref role="37wK5l" to="lui2:~ModelAccess.runWriteAction(java.lang.Runnable)" resolve="runWriteAction" />
              <node concept="2ShNRf" id="4RAMNF6FzgS" role="37wK5m">
                <node concept="YeOm9" id="4RAMNF6FzgT" role="2ShVmc">
                  <node concept="1Y3b0j" id="4RAMNF6FzgU" role="YeSDq">
                    <ref role="1Y3XeK" to="wyt6:~Runnable" resolve="Runnable" />
                    <ref role="37wK5l" to="wyt6:~Object.&lt;init&gt;()" resolve="Object" />
                    <node concept="3clFb_" id="4RAMNF6FzgV" role="jymVt">
                      <property role="TrG5h" value="run" />
                      <node concept="2AHcQZ" id="4RAMNF6FzgW" role="2AJF6D">
                        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                      </node>
                      <node concept="3clFbS" id="4RAMNF6FzgX" role="3clF47">
                        <node concept="3cpWs8" id="4RAMNF6FzgY" role="3cqZAp">
                          <node concept="3cpWsn" id="4RAMNF6FzgZ" role="3cpWs9">
                            <property role="TrG5h" value="descriptor" />
                            <node concept="3uibUv" id="4RAMNF6Fzh0" role="1tU5fm">
                              <ref role="3uigEE" to="w1kc:~TrivialModelDescriptor" resolve="TrivialModelDescriptor" />
                            </node>
                            <node concept="2ShNRf" id="4RAMNF6Fzh1" role="33vP2m">
                              <node concept="1pGfFk" id="4RAMNF6Fzh2" role="2ShVmc">
                                <ref role="37wK5l" to="w1kc:~TrivialModelDescriptor.&lt;init&gt;(jetbrains.mps.smodel.SModel)" resolve="TrivialModelDescriptor" />
                                <node concept="2ShNRf" id="4RAMNF6Fzh3" role="37wK5m">
                                  <node concept="1pGfFk" id="4RAMNF6Fzh4" role="2ShVmc">
                                    <ref role="37wK5l" to="w1kc:~SModel.&lt;init&gt;(org.jetbrains.mps.openapi.model.SModelReference)" resolve="SModel" />
                                    <node concept="37vLTw" id="4RAMNF6Fzh5" role="37wK5m">
                                      <ref role="3cqZAo" node="4RAMNF6FuUf" resolve="modelRef" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6Fzh6" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6Fzh7" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6Fzh8" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FuU8" resolve="module" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6Fzh9" role="2OqNvi">
                              <ref role="37wK5l" to="31cb:~SModuleBase.registerModel(jetbrains.mps.extapi.model.SModelBase)" resolve="registerModel" />
                              <node concept="37vLTw" id="4RAMNF6Fzha" role="37wK5m">
                                <ref role="3cqZAo" node="4RAMNF6FzgZ" resolve="descriptor" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3Tm1VV" id="4RAMNF6Fzhb" role="1B3o_S" />
                      <node concept="3cqZAl" id="4RAMNF6Fzhc" role="3clF45" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="4RAMNF6FuUF" role="3cqZAp">
          <node concept="37vLTw" id="4RAMNF6FuUG" role="3cqZAk">
            <ref role="3cqZAo" node="4RAMNF6FuUf" resolve="modelRef" />
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="4RAMNF6FuUH" role="1B3o_S" />
      <node concept="3uibUv" id="4RAMNF6FuUI" role="3clF45">
        <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
      </node>
    </node>
    <node concept="2YIFZL" id="4RAMNF6FuUJ" role="jymVt">
      <property role="TrG5h" value="nodeRef" />
      <node concept="37vLTG" id="4RAMNF6FuUK" role="3clF46">
        <property role="TrG5h" value="modelRef" />
        <node concept="3uibUv" id="4RAMNF6FuUL" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SModelReference" resolve="SModelReference" />
        </node>
      </node>
      <node concept="3clFbS" id="4RAMNF6FuUM" role="3clF47">
        <node concept="3cpWs6" id="4RAMNF6FuUN" role="3cqZAp">
          <node concept="2ShNRf" id="4RAMNF6FwW9" role="3cqZAk">
            <node concept="1pGfFk" id="4RAMNF6FwWm" role="2ShVmc">
              <ref role="37wK5l" to="w1kc:~SNodePointer.&lt;init&gt;(org.jetbrains.mps.openapi.model.SModelReference,org.jetbrains.mps.openapi.model.SNodeId)" resolve="SNodePointer" />
              <node concept="37vLTw" id="4RAMNF6FwWn" role="37wK5m">
                <ref role="3cqZAo" node="4RAMNF6FuUK" resolve="modelRef" />
              </node>
              <node concept="2ShNRf" id="4RAMNF6FyZY" role="37wK5m">
                <node concept="1pGfFk" id="4RAMNF6Fz0a" role="2ShVmc">
                  <ref role="37wK5l" to="w1kc:~SNodeId$Regular.&lt;init&gt;(long)" resolve="SNodeId.Regular" />
                  <node concept="1adDum" id="4RAMNF6Fz0b" role="37wK5m">
                    <property role="1adDun" value="1L" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="4RAMNF6FuUS" role="1B3o_S" />
      <node concept="3uibUv" id="4RAMNF6FuUT" role="3clF45">
        <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
      </node>
    </node>
    <node concept="3clFb_" id="4RAMNF6FuUU" role="jymVt">
      <property role="TrG5h" value="close" />
      <node concept="2AHcQZ" id="4RAMNF6FuUV" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
      <node concept="3clFbS" id="4RAMNF6FuUW" role="3clF47">
        <node concept="1Dw8fO" id="4RAMNF6FuUX" role="3cqZAp">
          <node concept="3cpWsn" id="4RAMNF6FuUY" role="1Duv9x">
            <property role="TrG5h" value="i" />
            <node concept="10Oyi0" id="4RAMNF6FuV0" role="1tU5fm" />
            <node concept="3cpWsd" id="4RAMNF6FuV1" role="33vP2m">
              <node concept="2OqwBi" id="4RAMNF6Fz2C" role="3uHU7B">
                <node concept="37vLTw" id="4RAMNF6FwWs" role="2Oq$k0">
                  <ref role="3cqZAo" node="4RAMNF6FuNY" resolve="myProjects" />
                </node>
                <node concept="liA8E" id="4RAMNF6Fz2D" role="2OqNvi">
                  <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                </node>
              </node>
              <node concept="3cmrfG" id="4RAMNF6FuV3" role="3uHU7w">
                <property role="3cmrfH" value="1" />
              </node>
            </node>
          </node>
          <node concept="2d3UOw" id="4RAMNF6FuV4" role="1Dwp0S">
            <node concept="37vLTw" id="4RAMNF6FuV5" role="3uHU7B">
              <ref role="3cqZAo" node="4RAMNF6FuUY" resolve="i" />
            </node>
            <node concept="3cmrfG" id="4RAMNF6FuV6" role="3uHU7w">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
          <node concept="3uO5VW" id="4RAMNF6FuV8" role="1Dwrff">
            <node concept="37vLTw" id="4RAMNF6FuV9" role="2$L3a6">
              <ref role="3cqZAo" node="4RAMNF6FuUY" resolve="i" />
            </node>
          </node>
          <node concept="3clFbS" id="4RAMNF6FuVb" role="2LFqv$">
            <node concept="3cpWs8" id="4RAMNF6FuVd" role="3cqZAp">
              <node concept="3cpWsn" id="4RAMNF6FuVc" role="3cpWs9">
                <property role="TrG5h" value="project" />
                <node concept="3uibUv" id="4RAMNF6FuVe" role="1tU5fm">
                  <ref role="3uigEE" node="4RAMNF6FuMh" resolve="NodeAccessTestFixture.TestProject" />
                </node>
                <node concept="2OqwBi" id="4RAMNF6Fz56" role="33vP2m">
                  <node concept="37vLTw" id="4RAMNF6FwWw" role="2Oq$k0">
                    <ref role="3cqZAo" node="4RAMNF6FuNY" resolve="myProjects" />
                  </node>
                  <node concept="liA8E" id="4RAMNF6Fz57" role="2OqNvi">
                    <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                    <node concept="37vLTw" id="4RAMNF6Fz58" role="37wK5m">
                      <ref role="3cqZAo" node="4RAMNF6FuUY" resolve="i" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="4RAMNF6FuVh" role="3cqZAp">
              <node concept="3fqX7Q" id="4RAMNF6FuVi" role="3clFbw">
                <node concept="1eOMI4" id="4RAMNF6FuVk" role="3fr31v">
                  <node concept="2OqwBi" id="4RAMNF6Fz5$" role="1eOMHV">
                    <node concept="37vLTw" id="4RAMNF6FwW_" role="2Oq$k0">
                      <ref role="3cqZAo" node="4RAMNF6FuVc" resolve="project" />
                    </node>
                    <node concept="liA8E" id="4RAMNF6Fz5_" role="2OqNvi">
                      <ref role="37wK5l" to="z1c3:~Project.isDisposed()" resolve="isDisposed" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3clFbS" id="4RAMNF6FuVm" role="3clFbx">
                <node concept="3clFbF" id="4RAMNF6FuVn" role="3cqZAp">
                  <node concept="2OqwBi" id="4RAMNF6Fz5J" role="3clFbG">
                    <node concept="37vLTw" id="4RAMNF6FwWD" role="2Oq$k0">
                      <ref role="3cqZAo" node="4RAMNF6FuVc" resolve="project" />
                    </node>
                    <node concept="liA8E" id="4RAMNF6Fz5K" role="2OqNvi">
                      <ref role="37wK5l" node="4RAMNF6FuNr" resolve="dispose" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4RAMNF6FuVp" role="3cqZAp">
          <node concept="2OqwBi" id="4RAMNF6Fz8d" role="3clFbG">
            <node concept="37vLTw" id="4RAMNF6FwWH" role="2Oq$k0">
              <ref role="3cqZAo" node="4RAMNF6FuNY" resolve="myProjects" />
            </node>
            <node concept="liA8E" id="4RAMNF6Fz8e" role="2OqNvi">
              <ref role="37wK5l" to="33ny:~List.clear()" resolve="clear" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4RAMNF6FuVr" role="3cqZAp">
          <node concept="2OqwBi" id="4RAMNF6FzhC" role="3clFbG">
            <node concept="2OqwBi" id="4RAMNF6Fz8C" role="2Oq$k0">
              <node concept="37vLTw" id="4RAMNF6FwWT" role="2Oq$k0">
                <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
              </node>
              <node concept="liA8E" id="4RAMNF6Fz8D" role="2OqNvi">
                <ref role="37wK5l" to="w1kc:~MPSModuleRepository.getModelAccess()" resolve="getModelAccess" />
              </node>
            </node>
            <node concept="liA8E" id="4RAMNF6FzhD" role="2OqNvi">
              <ref role="37wK5l" to="lui2:~ModelAccess.runWriteAction(java.lang.Runnable)" resolve="runWriteAction" />
              <node concept="2ShNRf" id="4RAMNF6FzhE" role="37wK5m">
                <node concept="YeOm9" id="4RAMNF6FzhF" role="2ShVmc">
                  <node concept="1Y3b0j" id="4RAMNF6FzhG" role="YeSDq">
                    <ref role="1Y3XeK" to="wyt6:~Runnable" resolve="Runnable" />
                    <ref role="37wK5l" to="wyt6:~Object.&lt;init&gt;()" resolve="Object" />
                    <node concept="3clFb_" id="4RAMNF6FzhH" role="jymVt">
                      <property role="TrG5h" value="run" />
                      <node concept="2AHcQZ" id="4RAMNF6FzhI" role="2AJF6D">
                        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                      </node>
                      <node concept="3clFbS" id="4RAMNF6FzhJ" role="3clF47">
                        <node concept="1DcWWT" id="4RAMNF6FzhK" role="3cqZAp">
                          <node concept="37vLTw" id="4RAMNF6FzhL" role="1DdaDG">
                            <ref role="3cqZAo" node="4RAMNF6FuO5" resolve="myNonProjectModules" />
                          </node>
                          <node concept="3cpWsn" id="4RAMNF6FzhM" role="1Duv9x">
                            <property role="TrG5h" value="module" />
                            <node concept="3uibUv" id="4RAMNF6FzhN" role="1tU5fm">
                              <ref role="3uigEE" to="lui2:~SModule" resolve="SModule" />
                            </node>
                          </node>
                          <node concept="3clFbS" id="4RAMNF6FzhO" role="2LFqv$">
                            <node concept="3clFbF" id="4RAMNF6FzhP" role="3cqZAp">
                              <node concept="2OqwBi" id="4RAMNF6F$rU" role="3clFbG">
                                <node concept="37vLTw" id="4RAMNF6FzhR" role="2Oq$k0">
                                  <ref role="3cqZAo" node="4RAMNF6FuNH" resolve="myRootRepo" />
                                </node>
                                <node concept="liA8E" id="4RAMNF6F$rV" role="2OqNvi">
                                  <ref role="37wK5l" to="w1kc:~MPSModuleRepository.unregisterModule(org.jetbrains.mps.openapi.module.SModule,jetbrains.mps.smodel.MPSModuleOwner)" resolve="unregisterModule" />
                                  <node concept="37vLTw" id="4RAMNF6F$rW" role="37wK5m">
                                    <ref role="3cqZAo" node="4RAMNF6FzhM" resolve="module" />
                                  </node>
                                  <node concept="37vLTw" id="4RAMNF6F$rX" role="37wK5m">
                                    <ref role="3cqZAo" node="4RAMNF6FuNT" resolve="myNonProjectOwner" />
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="4RAMNF6FzhU" role="3cqZAp">
                          <node concept="2OqwBi" id="4RAMNF6F$uq" role="3clFbG">
                            <node concept="37vLTw" id="4RAMNF6FzhW" role="2Oq$k0">
                              <ref role="3cqZAo" node="4RAMNF6FuO5" resolve="myNonProjectModules" />
                            </node>
                            <node concept="liA8E" id="4RAMNF6F$ur" role="2OqNvi">
                              <ref role="37wK5l" to="33ny:~List.clear()" resolve="clear" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3Tm1VV" id="4RAMNF6FzhX" role="1B3o_S" />
                      <node concept="3cqZAl" id="4RAMNF6FzhY" role="3clF45" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4RAMNF6FuVN" role="3cqZAp">
          <node concept="2YIFZM" id="4RAMNF6FwXf" role="3clFbG">
            <ref role="1Pybhc" to="18ew:~FileUtil" resolve="FileUtil" />
            <ref role="37wK5l" to="18ew:~FileUtil.delete(java.io.File)" resolve="delete" />
            <node concept="37vLTw" id="4RAMNF6FwXg" role="37wK5m">
              <ref role="3cqZAo" node="4RAMNF6FuNP" resolve="myTempDir" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="4RAMNF6FuVQ" role="1B3o_S" />
      <node concept="3cqZAl" id="4RAMNF6FuVR" role="3clF45" />
    </node>
    <node concept="312cEu" id="4RAMNF6FuMh" role="jymVt">
      <property role="TrG5h" value="TestProject" />
      <node concept="3Tm1VV" id="4RAMNF6FuMi" role="1B3o_S" />
      <node concept="3uibUv" id="4RAMNF6FuMj" role="1zkMxy">
        <ref role="3uigEE" to="z1c3:~ProjectBase" resolve="ProjectBase" />
      </node>
      <node concept="3uibUv" id="4RAMNF6FuMk" role="EKbjA">
        <ref role="3uigEE" to="z1c3:~FileBasedProject" resolve="FileBasedProject" />
      </node>
      <node concept="312cEg" id="4RAMNF6FuMl" role="jymVt">
        <property role="TrG5h" value="myProjectFile" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="4RAMNF6FuMn" role="1tU5fm">
          <ref role="3uigEE" to="guwi:~File" resolve="File" />
        </node>
        <node concept="3Tm6S6" id="4RAMNF6FuMo" role="1B3o_S" />
      </node>
      <node concept="3clFbW" id="4RAMNF6FuMp" role="jymVt">
        <node concept="3cqZAl" id="4RAMNF6FuMq" role="3clF45" />
        <node concept="37vLTG" id="4RAMNF6FuMr" role="3clF46">
          <property role="TrG5h" value="name" />
          <node concept="3uibUv" id="4RAMNF6FuMs" role="1tU5fm">
            <ref role="3uigEE" to="wyt6:~String" resolve="String" />
          </node>
        </node>
        <node concept="37vLTG" id="4RAMNF6FuMt" role="3clF46">
          <property role="TrG5h" value="platform" />
          <node concept="3uibUv" id="4RAMNF6FuMu" role="1tU5fm">
            <ref role="3uigEE" to="wyuk:~ComponentHost" resolve="ComponentHost" />
          </node>
        </node>
        <node concept="37vLTG" id="4RAMNF6FuMv" role="3clF46">
          <property role="TrG5h" value="projectFile" />
          <node concept="3uibUv" id="4RAMNF6FuMw" role="1tU5fm">
            <ref role="3uigEE" to="guwi:~File" resolve="File" />
          </node>
        </node>
        <node concept="3clFbS" id="4RAMNF6FuMx" role="3clF47">
          <node concept="XkiVB" id="4RAMNF6FwXj" role="3cqZAp">
            <ref role="37wK5l" to="z1c3:~ProjectBase.&lt;init&gt;(java.lang.String,jetbrains.mps.components.ComponentHost,boolean)" resolve="ProjectBase" />
            <node concept="37vLTw" id="4RAMNF6FwXk" role="37wK5m">
              <ref role="3cqZAo" node="4RAMNF6FuMr" resolve="name" />
            </node>
            <node concept="37vLTw" id="4RAMNF6FwXl" role="37wK5m">
              <ref role="3cqZAo" node="4RAMNF6FuMt" resolve="platform" />
            </node>
            <node concept="3clFbT" id="4RAMNF6FwXm" role="37wK5m" />
          </node>
          <node concept="3cpWs8" id="4RAMNF6FuMz" role="3cqZAp">
            <node concept="3cpWsn" id="4RAMNF6FuMy" role="3cpWs9">
              <property role="TrG5h" value="rootRepo" />
              <node concept="3uibUv" id="4RAMNF6FuM$" role="1tU5fm">
                <ref role="3uigEE" to="w1kc:~MPSModuleRepository" resolve="MPSModuleRepository" />
              </node>
              <node concept="2OqwBi" id="4RAMNF6Fz9b" role="33vP2m">
                <node concept="37vLTw" id="4RAMNF6FwXq" role="2Oq$k0">
                  <ref role="3cqZAo" node="4RAMNF6FuMt" resolve="platform" />
                </node>
                <node concept="liA8E" id="4RAMNF6Fz9c" role="2OqNvi">
                  <ref role="37wK5l" to="wyuk:~ComponentHost.findComponent(java.lang.Class)" resolve="findComponent" />
                  <node concept="3VsKOn" id="4RAMNF6Fz9d" role="37wK5m">
                    <ref role="3VsUkX" to="w1kc:~MPSModuleRepository" resolve="MPSModuleRepository" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbJ" id="4RAMNF6FuMC" role="3cqZAp">
            <node concept="3clFbC" id="4RAMNF6FuMD" role="3clFbw">
              <node concept="37vLTw" id="4RAMNF6FuME" role="3uHU7B">
                <ref role="3cqZAo" node="4RAMNF6FuMy" resolve="rootRepo" />
              </node>
              <node concept="10Nm6u" id="4RAMNF6FuMF" role="3uHU7w" />
            </node>
            <node concept="3clFbS" id="4RAMNF6FuMH" role="3clFbx">
              <node concept="YS8fn" id="4RAMNF6FuMK" role="3cqZAp">
                <node concept="2ShNRf" id="4RAMNF6FwXt" role="YScLw">
                  <node concept="1pGfFk" id="4RAMNF6FwXG" role="2ShVmc">
                    <ref role="37wK5l" to="wyt6:~IllegalStateException.&lt;init&gt;(java.lang.String)" resolve="IllegalStateException" />
                    <node concept="Xl_RD" id="4RAMNF6FwXH" role="37wK5m">
                      <property role="Xl_RC" value="MPSModuleRepository component is not available" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3cpWs8" id="4RAMNF6FuMM" role="3cqZAp">
            <node concept="3cpWsn" id="4RAMNF6FuML" role="3cpWs9">
              <property role="TrG5h" value="pma" />
              <node concept="3uibUv" id="4RAMNF6FuMN" role="1tU5fm">
                <ref role="3uigEE" to="z1c3:~ProjectModelAccess" resolve="ProjectModelAccess" />
              </node>
              <node concept="2ShNRf" id="4RAMNF6FwXI" role="33vP2m">
                <node concept="1pGfFk" id="4RAMNF6Fx0h" role="2ShVmc">
                  <ref role="37wK5l" to="z1c3:~ProjectModelAccess.&lt;init&gt;(jetbrains.mps.project.Project,org.jetbrains.mps.openapi.module.ModelAccess)" resolve="ProjectModelAccess" />
                  <node concept="Xjq3P" id="4RAMNF6Fx0i" role="37wK5m" />
                  <node concept="2OqwBi" id="4RAMNF6Fzim" role="37wK5m">
                    <node concept="37vLTw" id="4RAMNF6Fz9h" role="2Oq$k0">
                      <ref role="3cqZAo" node="4RAMNF6FuMy" resolve="rootRepo" />
                    </node>
                    <node concept="liA8E" id="4RAMNF6Fzin" role="2OqNvi">
                      <ref role="37wK5l" to="w1kc:~MPSModuleRepository.getModelAccess()" resolve="getModelAccess" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3cpWs8" id="4RAMNF6FuMS" role="3cqZAp">
            <node concept="3cpWsn" id="4RAMNF6FuMR" role="3cpWs9">
              <property role="TrG5h" value="repo" />
              <node concept="3uibUv" id="4RAMNF6FuMT" role="1tU5fm">
                <ref role="3uigEE" to="z1c3:~ProjectRepository" resolve="ProjectRepository" />
              </node>
              <node concept="2ShNRf" id="4RAMNF6Fx0k" role="33vP2m">
                <node concept="1pGfFk" id="4RAMNF6Fx3b" role="2ShVmc">
                  <ref role="37wK5l" to="z1c3:~ProjectRepository.&lt;init&gt;(jetbrains.mps.project.Project,jetbrains.mps.extapi.module.SRepositoryExt,jetbrains.mps.extapi.module.SRepositoryRegistry,org.jetbrains.mps.openapi.module.ModelAccess)" resolve="ProjectRepository" />
                  <node concept="Xjq3P" id="4RAMNF6Fx3c" role="37wK5m" />
                  <node concept="37vLTw" id="4RAMNF6Fx3d" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FuMy" resolve="rootRepo" />
                  </node>
                  <node concept="2OqwBi" id="4RAMNF6Fzix" role="37wK5m">
                    <node concept="37vLTw" id="4RAMNF6Fz9m" role="2Oq$k0">
                      <ref role="3cqZAo" node="4RAMNF6FuMt" resolve="platform" />
                    </node>
                    <node concept="liA8E" id="4RAMNF6Fziy" role="2OqNvi">
                      <ref role="37wK5l" to="wyuk:~ComponentHost.findComponent(java.lang.Class)" resolve="findComponent" />
                      <node concept="3VsKOn" id="4RAMNF6Fziz" role="37wK5m">
                        <ref role="3VsUkX" to="31cb:~SRepositoryRegistry" resolve="SRepositoryRegistry" />
                      </node>
                    </node>
                  </node>
                  <node concept="37vLTw" id="4RAMNF6Fx3g" role="37wK5m">
                    <ref role="3cqZAo" node="4RAMNF6FuML" resolve="pma" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="4RAMNF6FuN1" role="3cqZAp">
            <node concept="2OqwBi" id="4RAMNF6Fz9$" role="3clFbG">
              <node concept="37vLTw" id="4RAMNF6Fx3k" role="2Oq$k0">
                <ref role="3cqZAo" node="4RAMNF6FuMR" resolve="repo" />
              </node>
              <node concept="liA8E" id="4RAMNF6Fz9_" role="2OqNvi">
                <ref role="37wK5l" to="z1c3:~ProjectRepository.init()" resolve="init" />
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="4RAMNF6FuN3" role="3cqZAp">
            <node concept="1rXfSq" id="4RAMNF6FuN4" role="3clFbG">
              <ref role="37wK5l" to="z1c3:~Project.initRepository(jetbrains.mps.project.ProjectRepository)" resolve="initRepository" />
              <node concept="37vLTw" id="4RAMNF6FuN5" role="37wK5m">
                <ref role="3cqZAo" node="4RAMNF6FuMR" resolve="repo" />
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="4RAMNF6FuN6" role="3cqZAp">
            <node concept="37vLTI" id="4RAMNF6FuN7" role="3clFbG">
              <node concept="37vLTw" id="4RAMNF6FuN8" role="37vLTJ">
                <ref role="3cqZAo" node="4RAMNF6FuMl" resolve="myProjectFile" />
              </node>
              <node concept="37vLTw" id="4RAMNF6FuN9" role="37vLTx">
                <ref role="3cqZAo" node="4RAMNF6FuMv" resolve="projectFile" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3Tm1VV" id="4RAMNF6FuNe" role="1B3o_S" />
      </node>
      <node concept="3clFb_" id="4RAMNF6FuNf" role="jymVt">
        <property role="TrG5h" value="save" />
        <node concept="2AHcQZ" id="4RAMNF6FuNg" role="2AJF6D">
          <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
        </node>
        <node concept="3clFbS" id="4RAMNF6FuNh" role="3clF47" />
        <node concept="3Tm1VV" id="4RAMNF6FuNi" role="1B3o_S" />
        <node concept="3cqZAl" id="4RAMNF6FuNj" role="3clF45" />
      </node>
      <node concept="3clFb_" id="4RAMNF6FuNk" role="jymVt">
        <property role="TrG5h" value="getProjectFile" />
        <node concept="2AHcQZ" id="4RAMNF6FuNl" role="2AJF6D">
          <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
        </node>
        <node concept="3clFbS" id="4RAMNF6FuNm" role="3clF47">
          <node concept="3cpWs6" id="4RAMNF6FuNn" role="3cqZAp">
            <node concept="37vLTw" id="4RAMNF6FuNo" role="3cqZAk">
              <ref role="3cqZAo" node="4RAMNF6FuMl" resolve="myProjectFile" />
            </node>
          </node>
        </node>
        <node concept="3Tm1VV" id="4RAMNF6FuNp" role="1B3o_S" />
        <node concept="3uibUv" id="4RAMNF6FuNq" role="3clF45">
          <ref role="3uigEE" to="guwi:~File" resolve="File" />
        </node>
      </node>
      <node concept="3clFb_" id="4RAMNF6FuNr" role="jymVt">
        <property role="TrG5h" value="dispose" />
        <node concept="2AHcQZ" id="4RAMNF6FuNs" role="2AJF6D">
          <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
        </node>
        <node concept="3clFbS" id="4RAMNF6FuNt" role="3clF47">
          <node concept="3clFbJ" id="4RAMNF6FuNu" role="3cqZAp">
            <node concept="1rXfSq" id="4RAMNF6FuNv" role="3clFbw">
              <ref role="37wK5l" to="z1c3:~ProjectBase.isOpened()" resolve="isOpened" />
            </node>
            <node concept="3clFbS" id="4RAMNF6FuNx" role="3clFbx">
              <node concept="3clFbF" id="4RAMNF6FuNy" role="3cqZAp">
                <node concept="1rXfSq" id="4RAMNF6FuNz" role="3clFbG">
                  <ref role="37wK5l" to="z1c3:~ProjectBase.projectClosed()" resolve="projectClosed" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="4RAMNF6FuN$" role="3cqZAp">
            <node concept="3nyPlj" id="4RAMNF6FuN_" role="3clFbG">
              <ref role="37wK5l" to="z1c3:~Project.dispose()" resolve="dispose" />
            </node>
          </node>
        </node>
        <node concept="3Tm1VV" id="4RAMNF6FuNA" role="1B3o_S" />
        <node concept="3cqZAl" id="4RAMNF6FuNB" role="3clF45" />
      </node>
    </node>
  </node>
</model>

