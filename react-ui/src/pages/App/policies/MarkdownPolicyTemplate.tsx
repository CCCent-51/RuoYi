import React from 'react';
import { Card, Typography } from 'antd';
import ReactMarkdown from 'react-markdown';
import remarkGfm from 'remark-gfm';

const { Title, Text } = Typography;

type Props = {
  title?: string;
  effectiveDate?: string;
  markdown: string;
};

const MarkdownPolicyTemplate: React.FC<Props> = ({ title, effectiveDate, markdown }) => {
  return (
    <div style={{ minHeight: '100vh', padding: 24, background: '#f6f8fa' }}>
      <div style={{ maxWidth: 1000, margin: '0 auto' }}>
        <Card bodyStyle={{ padding: 32 }}>
          {title && <Title level={2}>{title}</Title>}
          {effectiveDate && (
            <Text type="secondary" style={{ display: 'block', marginBottom: 16 }}>
              生效时间：{effectiveDate}
            </Text>
          )}

          <div style={{ marginTop: 24 }}>
            <ReactMarkdown remarkPlugins={[remarkGfm]}>{markdown}</ReactMarkdown>
          </div>
        </Card>
      </div>
    </div>
  );
};

export default MarkdownPolicyTemplate;


