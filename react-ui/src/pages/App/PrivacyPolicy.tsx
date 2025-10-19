import React from 'react';
import { Card, Typography, Divider, Space } from 'antd';

const { Title, Paragraph, Text } = Typography;

const PrivacyPolicy: React.FC = () => {

  // 内联样式定义
  const containerStyle: React.CSSProperties = {
    minHeight: '100vh',
    background: 'linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%)',
    padding: '24px',
  };

  const headerStyle: React.CSSProperties = {
    textAlign: 'center',
    marginBottom: '32px',
    position: 'relative',
  };

  const mainTitleStyle: React.CSSProperties = {
    color: '#1f2937',
    fontSize: '36px',
    fontWeight: 700,
    marginBottom: '16px',
    textShadow: '0 2px 4px rgba(0, 0, 0, 0.1)',
  };

  const updateInfoStyle: React.CSSProperties = {
    display: 'flex',
    justifyContent: 'center',
    gap: '24px',
    fontSize: '14px',
    color: '#6b7280',
  };

  const contentCardStyle: React.CSSProperties = {
    maxWidth: '1000px',
    margin: '0 auto',
    borderRadius: '12px',
    boxShadow: '0 10px 25px rgba(0, 0, 0, 0.1)',
    border: 'none',
  };

  const cardBodyStyle: React.CSSProperties = {
    padding: '48px',
  };

  const sectionStyle: React.CSSProperties = {
    marginBottom: '32px',
  };

  const subsectionStyle: React.CSSProperties = {
    margin: '20px 0',
    padding: '20px',
    background: '#fafbfc',
    borderRadius: '8px',
    borderLeft: '4px solid #52c41a',
  };

  const listStyle: React.CSSProperties = {
    listStyle: 'none',
    padding: 0,
    margin: '16px 0',
  };

  const listItemStyle: React.CSSProperties = {
    position: 'relative',
    paddingLeft: '24px',
    marginBottom: '12px',
    lineHeight: 1.6,
    color: '#374151',
  };

  const listItemBeforeStyle: React.CSSProperties = {
    content: '"✓"',
    color: '#52c41a',
    fontWeight: 'bold',
    position: 'absolute',
    left: 0,
    top: 0,
  };

  const companyInfoStyle: React.CSSProperties = {
    textAlign: 'center',
    padding: '32px',
    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    borderRadius: '12px',
    color: 'white',
    marginTop: '32px',
  };

  return (
    <div style={containerStyle}>
      <div style={headerStyle}>
        <Title level={1} style={mainTitleStyle}>隐私政策</Title>
        <div style={updateInfoStyle}>
          <Text type="secondary">更新时间：2025年10月18日</Text>
          <Text type="secondary">生效时间：2025年10月18日</Text>
        </div>
      </div>

      <Card style={contentCardStyle} bodyStyle={cardBodyStyle}>
        <Space direction="vertical" size="large" style={{ width: '100%' }}>
          <div>
            <Title level={2}>导言</Title>
            <Paragraph>
              为说明 <Text strong>每日天文图鉴壁纸</Text> （以下简称"本软件"）会如何收集、使用和存储你的个人信息及你享有何种权利，<Text strong>河北安锲科技有限公司</Text> （以下简称"我们"）将通过本政策向你阐述相关事宜，其中要点如下：
            </Paragraph>
            
            <Paragraph>
              我们将逐一说明我们收集的你的个人信息类型及其对应的用途，以便你了解我们针对某一特定功能所收集的具体个人信息的类别、使用理由及收集方式。
            </Paragraph>
            <Paragraph>
              目前，本软件不会主动共享或转让你的个人信息至我们外的第三方，如存在其他共享或转让你的个人信息或你需要我们将你的个人信息共享或转让至我们外的第三方情形时，我们会直接征得或确认第三方征得你对上述行为的明示同意，但因保护用户权益等需要的除外。此外，我们会对对外提供信息的行为进行风险评估。
            </Paragraph>
            <Paragraph>
              你可以通过本政策所列途径查阅、更正、删除、复制你的部分个人信息，也可以改变部分授权同意、注销账号。
            </Paragraph>
            <Paragraph>
              您同意本基本功能隐私政策仅代表你同意本应用登录注册、搜索、阅读等主要功能收集、处理你的相关必要个人信息，不代表同意拓展功能收集个人信息，拓展功能收集的个人信息将在你使用具体功能时单独征求你的同意。
            </Paragraph>
            <Paragraph>
              如你想了解更加详尽的信息，请根据以下索引阅读相应章节：
            </Paragraph>

            <ul style={listStyle}>
              <li style={listItemStyle}>
                <span style={listItemBeforeStyle}></span>
                一、我们如何收集和使用个人信息
              </li>
              <li style={listItemStyle}>
                <span style={listItemBeforeStyle}></span>
                二、Cookie及同类技术
              </li>
              <li style={listItemStyle}>
                <span style={listItemBeforeStyle}></span>
                三、我们如何分享、转移、保留、保存或披露个人信息
              </li>
              <li style={listItemStyle}>
                <span style={listItemBeforeStyle}></span>
                四、我们如何保护个人信息
              </li>
              <li style={listItemStyle}>
                <span style={listItemBeforeStyle}></span>
                五、你的权利
              </li>
              <li style={listItemStyle}>
                <span style={listItemBeforeStyle}></span>
                六、我们如何处理未成年人的个人信息
              </li>
              <li style={listItemStyle}>
                <span style={listItemBeforeStyle}></span>
                七、个人信息的存储地点与期限
              </li>
              <li style={listItemStyle}>
                <span style={listItemBeforeStyle}></span>
                八、本政策的变更
              </li>
              <li style={listItemStyle}>
                <span style={listItemBeforeStyle}></span>
                九、如何联系我们
              </li>
            </ul>
          </div>

          <Divider />

          <div style={sectionStyle}>
            <Title level={2}>一、我们如何收集和使用个人信息</Title>
            
            <div style={subsectionStyle}>
              <Title level={4}>1.1</Title>
              <Paragraph>
                个人信息是指以电子或者其他方式记录的、能够单独或者与其他信息结合识别特定自然人身份或者反映特定自然人活动情况的各种信息。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>1.2</Title>
              <Paragraph>
                在你使用本软件服务的过程中，我们会按照如下方式收集你在使用服务时主动提供或因为使用服务而产生的信息，用以向你提供服务、优化我们的服务以及保障你的账号安全：
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>1.2.1</Title>
              <Paragraph>
                当你使用本软件服务时，为保障你正常使用我们的服务，维护我们服务的正常运行，适配你的手机展示，以及保障操作环境稳定与你的账号安全，我们会收集你的操作系统、设备标识符（AndroidID）、本软件版本号、设备启动时间、系统版本、设备型号、物理内存、硬盘、系统更新时间、运营商、IP地址、时区、国家、语言、广告标识符（OAID、IDFA）、接入网络的方式、类型和状态、操作日志、服务日志信息（你在本软件内搜索、查看的信息、服务故障信息、引荐网址信息），这类信息是为你提供服务必须收集的基础信息。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>1.2.2</Title>
              <Paragraph>
                当你保存图片时，若你使用的是安卓9及以下版本的设备，我们将申请使用你的存储权限，以用于保存图片，这是实现该等功能所必需的。不授权将导致你无法使用该等功能，但不影响你使用其他功能。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>1.2.3</Title>
              <Paragraph>
                当你使用拍摄、扫描功能时，需要调用你的相机和麦克风权限。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>1.2.4</Title>
              <Paragraph>
                如果你联系我们的客服，我们可能需要你提供必要的个人信息进行身份验证，以保证你的账号安全。为根据你的诉求提供服务，经过你的授权，人工客服人员需要在你授权范围内查询或核验你的相关信息，我们将尽可能采取技术和管理措施保障你的信息安全和保密，并在必要范围内进行使用。我们可能还会保存你的联系方式（你使用的或主动提供的手机号码、微信号、QQ号或其他联系方式）、你与我们的通信记录和内容，以及其他必要信息，以便为你提供和记录客户服务。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>1.3</Title>
              <Paragraph>
                根据相关法律法规及国家标准，在以下情形中，我们会收集、使用你的个人信息，而无需征求你的同意：
              </Paragraph>
              <ul style={listStyle}>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  为订立、履行个人作为一方当事人的合同所必需；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  为履行法定职责或者法定义务所必需；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  为应对突发公共卫生事件，或者紧急情况下为保护自然人的生命健康和财产安全所必需；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  为公共利益实施新闻报道、舆论监督等行为，在合理的范围内处理个人信息；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  依照相关规定在合理的范围内处理个人自行公开或者其他已经合法公开的个人信息；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  法律、行政法规规定的其他情形。
                </li>
              </ul>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>1.4</Title>
              <Paragraph>
                你理解并同意：当我们拟将你的信息用于本政策未载明的其它用途时，将事先征求你的同意。当我们拟将基于特定目的收集的你的信息用于其他目的时，将事先征求你的同意。
              </Paragraph>
            </div>
          </div>

          <div style={sectionStyle}>
            <Title level={2}>二、Cookie及同类技术</Title>
            
            <div style={subsectionStyle}>
              <Title level={4}>2.1</Title>
              <Paragraph>
                为确保本软件的正常运行，我们会在你的设备上存储名为Cookie的小数据文件。Cookie通常包含标识符（用户账号标识、登录态信息）、站点名称以及一些号码和字符。借助于Cookie，我们能够确保本软件的正常运转、简化你重复操作的步骤（如登录），从而提升你的使用体验。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>2.2</Title>
              <Paragraph>
                我们不会将Cookie用于本政策所述目的之外的用途。当你使用网页版时，你可根据自己的偏好管理或删除Cookie。
              </Paragraph>
            </div>
          </div>

          <div style={sectionStyle}>
            <Title level={2}>三、我们如何分享、转移、保留、保存或披露个人信息</Title>
            
            <div style={subsectionStyle}>
              <Title level={4}>3.1</Title>
              <Paragraph>
                我们可能会与第三方软件工具开发包（SDK）或其他类似的应用程序类服务商分享你的个人信息，以保障本软件的稳定运行和相应功能的实现。我们与第三方共享个人信息的详情请见《第三方SDK及信息共享清单》。你可以通过查看第三方的数据使用和保护规则。请注意，第三方SDK可能由于版本升级、策略调整等原因导致其个人信息处理类型发生变化，请以其公示的官方说明为准。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>3.2</Title>
              <Paragraph>
                除了上述情形之外，我们不会向其他第三方分享可用于识别你个人身份的信息，除非事先得到你的明确授权。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>3.3</Title>
              <Paragraph>
                随着我们业务的持续发展，我们有可能进行合并、收购、资产转让等交易，我们将告知你相关情形，按照法律法规及不低于本隐私保护指引所要求的标准继续保护或要求新的控制者继续保护你的个人信息。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>3.4</Title>
              <Paragraph>
                我们或我们的关联公司还可能为以下需要而保留、保存或披露你的个人信息：
              </Paragraph>
              <ul style={listStyle}>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  遵守适用的法律法规；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  遵守法院命令或其他法律程序的规定；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  遵守相关政府机关的要求；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  为遵守适用的法律法规、维护社会公共利益，或保护我们的客户、我们的其他用户或雇员的人身和财产安全或合法权益所合理必需的用途。
                </li>
              </ul>
            </div>
          </div>

          <div style={sectionStyle}>
            <Title level={2}>四、我们如何保护个人信息</Title>
            
            <div style={subsectionStyle}>
              <Title level={4}>4.1</Title>
              <Paragraph>
                我们已使用符合业界标准的安全防护措施保护你提供的个人信息，防止数据遭到未经授权的访问、公开披露、使用、修改、损坏或丢失。我们将采取一切合理可行的措施，保护你的个人信息。例如，我们将使用加密技术（例如，SSL）、匿名化处理等手段保护个人信息；我们将使用受信赖的保护机制防止数据遭到恶意攻击；我们将部署访问控制机制，确保仅授权人员能访问个人信息；我们将加强员工对于保护个人信息重要性的认识。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>4.2</Title>
              <Paragraph>
                我们将采取一切合理可行的措施，确保未收集无关的个人信息。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>4.3</Title>
              <Paragraph>
                互联网并非绝对安全的环境，我们强烈建议你妥善保管自己的账号与密码，协助我们保证你的账号安全。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>4.4</Title>
              <Paragraph>
                互联网并非绝对安全的环境，我们将尽力确保或担保你发送给我们的任何信息的安全性。我们也请你理解，任何安全措施都无法做到无懈可击。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>4.5</Title>
              <Paragraph>
                若不幸发生个人信息安全事件，我们将按照法律法规的要求，及时向你告知以下情况：安全事件的基本情况和可能的影响、我们已采取或拟采取的处置措施、你可自主防范和降低风险的建议、对你的补救措施等。我们将及时将事件相关情况以公告或推送通知等合适的方式向你告知。同时，我们还将按照监管部门要求，主动上报个人信息安全事件的处置情况。
              </Paragraph>
            </div>
          </div>

          <div style={sectionStyle}>
            <Title level={2}>五、你的权利</Title>
            <Paragraph>
              按照中国相关的法律、法规、标准，以及其他国家、地区的通行做法，我们保障你对自己的个人信息行使以下权利（你可以使用本软件手机版App以完整行使以下权利，当你通过本软件墨水屏版、小程序版、网页版使用本软件服务时，你将只能使用相应版本提供的部分功能）：
            </Paragraph>
            
            <div style={subsectionStyle}>
              <Title level={4}>5.1 查询、更正、获取您个人信息副本</Title>
              <Paragraph>
                请发送邮件至jinzilong12345@163.com进行查询、更正、获取您个人信息副本。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>5.2 撤回您授权同意的范围</Title>
              <Paragraph>
                每个业务功能需要一些基本的个人信息才能够得以完成，具体请见本政策第一条。对于额外个人信息的收集和使用，您可以点击相应按钮以示同意，或要求更改您授权同意的范围。需要特别注意的是，当您在首次使用同意隐私政策和用户协议后，后续再次打开或者使用时，我们将不会进行二次询问。您可以在产品中"我的—"清除缓存""撤回您的授权。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>5.3 停止运营向您告知</Title>
              <Paragraph>
                如我们停止运营，我们将及时停止收集您个人信息的活动，将停止运营的通知以逐一送达或公告的形式通知您，并对所持有的您的个人信息进行删除或匿名化处理。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>5.4 访问隐私政策</Title>
              <Paragraph>
                您可以在快应用内的"我的"－"隐私政策"查看本隐私政策的全部内容。
              </Paragraph>
            </div>

            <Paragraph>
              请你了解，本隐私政策中所述的相关服务可能会根据您所使用的手机型号、系统版本、快应用程序版本、移动客户端等因素而有所不同。最终的产品和服务以您所使用的快应用及相关服务为准。不同操作系统之间、本软件的不同版本之间，操作设置可能存在一定差异；此外，为了优化你的使用体验，我们也可能对操作设置进行调整。故以上指引仅供参考。
            </Paragraph>
          </div>

          <div style={sectionStyle}>
            <Title level={2}>六、我们如何处理未成年人的个人信息</Title>
            
            <div style={subsectionStyle}>
              <Title level={4}>6.1</Title>
              <Paragraph>
                本软件和服务主要面向成年人。如果没有父母或监护人的同意，未成年人不应创建自己的用户账号和/或使用我们的产品、网站和服务。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>6.2</Title>
              <Paragraph>
                对于经父母或监护人同意而收集未成年人个人信息的情况，我们只会在法律允许、父母或监护人明确同意或者保护未成年人所必要的情况下处理此信息。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>6.3</Title>
              <Paragraph>
                《儿童隐私保护声明》是适用于14周岁以下的儿童用户的信息保护规则。在《儿童隐私保护声明》的适用范围内，如其与本政策存在不一致或矛盾之处，请以《儿童隐私保护声明》为准。
              </Paragraph>
            </div>
          </div>

          <div style={sectionStyle}>
            <Title level={2}>七、个人信息的存储地点与期限</Title>
            
            <div style={subsectionStyle}>
              <Title level={4}>7.1</Title>
              <Paragraph>
                我们在中华人民共和国境内收集和产生的个人信息，将存储在中华人民共和国境内。如果你的个人信息存储地点从中华人民共和国境内转移至中华人民共和国境外的，我们将严格依照法律的规定执行。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>7.2</Title>
              <Paragraph>
                我们仅在为实现本政策所述目的所必需的最短期限或法律、行政法规所规定的期限内保留你的个人信息。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>7.3</Title>
              <Paragraph>
                当个人信息的存储期限届满，或者我们的产品或服务发生停止运营的情形时，我们将以推送通知、公告等形式通知你，并在合理的期限内删除你的个人信息或进行匿名化处理。"匿名化处理"指通过对个人信息进行技术处理，使得个人信息主体无法被识别，且处理后的信息不能被复原的过程。
              </Paragraph>
            </div>
          </div>

          <div style={sectionStyle}>
            <Title level={2}>八、本政策的变更</Title>
            
            <div style={subsectionStyle}>
              <Title level={4}>8.1</Title>
              <Paragraph>
                我们的隐私政策可能变更。未经你明确同意，我们不会削减你按照本隐私政策所应享有的权利。当条款发生变更时，我们会在你登录及版本更新时以推送通知、弹窗或其他适当形式向你展示变更后的指引。
              </Paragraph>
            </div>

            <div style={subsectionStyle}>
              <Title level={4}>8.2</Title>
              <Paragraph>
                对于重大变更，我们将提供显著的通知。前述重大变更包括：
              </Paragraph>
              <ul style={listStyle}>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  我们的服务模式发生重大变化。如处理个人信息的目的、处理的个人信息类型、个人信息的使用方式等；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  我们在所有权结构、组织架构等方面发生重大变化。如业务调整、破产并购等引起的所有者变更等；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  个人信息共享、转让或公开披露的主要对象发生变化；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  你参与个人信息处理方面的权利及其行使方式发生重大变化；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  我们负责处理个人信息安全的责任部门、联络方式及投诉渠道发生变化时；
                </li>
                <li style={listItemStyle}>
                  <span style={listItemBeforeStyle}></span>
                  个人信息安全影响评估报告表明存在高风险时。
                </li>
              </ul>
            </div>
          </div>

          <div style={sectionStyle}>
            <Title level={2}>九、如何联系我们</Title>
            <Paragraph>
              如果你对本隐私政策有任何疑问、意见或建议，请通过客服邮箱（jinzilong12345@163.com）与我们取得联系。
            </Paragraph>
            
            <div style={companyInfoStyle}>
              <Title level={4} style={{ color: 'white', marginBottom: '8px' }}>
                河北安锲科技有限公司
              </Title>
              <Text style={{ color: 'white', opacity: 0.8 }}>
                2025年10月18日
              </Text>
            </div>
          </div>
        </Space>
      </Card>
    </div>
  );
};

export default PrivacyPolicy;