/**
 * 신용평가 대상자 목록 페이지
 * CreditEvaluationTargetPage.tsx
 * 
 * 목적: 신용평가 대상자를 검색하고 목록을 조회하며, 신용평가 점수(Mock)를 확인하는 페이지
 * 주요 기능:
 * - 대상자 검색 (이름, 그룹, 상태)
 * - 대상자 목록 조회 (페이지네이션)
 * - 신용평가 점수 표시 (현재 백엔드 미지원으로 Mock 데이터 사용)
 * - 엑셀 다운로드 및 일괄 삭제
 */
import React, { useState, useEffect, useMemo } from 'react';
//
import {
    Card,
    Table,
    Button,
    Space,
    Form,
    Input,
    Select,
    message,
    Popconfirm,
    Tag,
    Typography,
    Divider,
} from 'antd';
import {
    SearchOutlined,
    ReloadOutlined,
    DeleteOutlined,
    FileExcelOutlined,
} from '@ant-design/icons';
import type { ColumnsType, TableRowSelection } from 'antd/es/table/interface';
import { personService } from '@/services/personService';
import type { PersonFull } from '@/types';
import './CreditEvaluationTargetPage.css';

const { Title, Text } = Typography;
const { Option } = Select;

// 확장된 PersonFull 타입 정의 (점수 필드 추가)
interface PersonWithScore extends PersonFull {
    recentScore?: number; // 신용평가 점수 (Mock)
}

const CreditEvaluationTargetPage: React.FC = () => {
    const [form] = Form.useForm();

    // 상태 관리
    const [loading, setLoading] = useState(false);
    const [dataSource, setDataSource] = useState<PersonWithScore[]>([]);
    const [total, setTotal] = useState(0);
    const [page, setPage] = useState(1);
    const [pageSize, setPageSize] = useState(10); // 기본 10건
    const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);

    // 데이터 조회 함수
    const fetchData = async (currentPage = page) => {
        setLoading(true);
        try {
            const searchValues = form.getFieldsValue();

            // API 호출
            const response = await personService.list({
                page: currentPage - 1, // 백엔드 0-based
                size: pageSize,
                ...searchValues,
            });

            if (response.success && response.data) {
                // Mock 점수 데이터 생성 (랜덤 300~900)
                const contentWithScore = response.data.content.map((item) => ({
                    ...item,
                    recentScore: Math.floor(Math.random() * (990 - 300 + 1)) + 300,
                }));

                setDataSource(contentWithScore);
                setTotal(response.data.totalCount);

                if (response.data.content.length === 0) {
                    message.info('조회된 데이터가 없습니다.');
                }
            } else {
                message.error(response.message || '데이터 조회에 실패했습니다.');
            }
        } catch (error: any) {
            console.error('데이터 조회 오류:', error);
            message.error(error?.message || '데이터 조회 중 오류가 발생했습니다.');
        } finally {
            setLoading(false);
        }
    };

    // 초기 로드
    useEffect(() => {
        fetchData();
    }, []);

    // 검색 핸들러
    const handleSearch = () => {
        setPage(1);
        fetchData(1);
    };

    // 초기화 핸들러
    const handleReset = () => {
        form.resetFields();
        setPage(1);
        fetchData(1);
    };

    // 일괄 삭제 핸들러
    const handleBatchDelete = async () => {
        if (selectedRowKeys.length === 0) {
            message.warning('삭제할 항목을 선택해주세요.');
            return;
        }

        setLoading(true);
        try {
            // 선택된 ID 목록 추출
            const personIds = selectedRowKeys as string[];
            await personService.deleteBatch(personIds);

            message.success(`${personIds.length}건이 삭제되었습니다.`);
            setSelectedRowKeys([]);
            fetchData(); // 재조회
        } catch (error: any) {
            console.error('일괄 삭제 오류:', error);
            message.error(error?.message || '삭제 중 오류가 발생했습니다.');
        } finally {
            setLoading(false);
        }
    };

    // 행 선택 설정
    const rowSelection: TableRowSelection<PersonWithScore> = {
        selectedRowKeys,
        onChange: (keys) => setSelectedRowKeys(keys),
    };

    // 테이블 컬럼 정의
    const columns: ColumnsType<PersonWithScore> = [
        {
            title: '이름',
            dataIndex: 'personNm',
            key: 'personNm',
            width: 120,
            align: 'center',
        },
        {
            title: '주민번호',
            dataIndex: 'personNo',
            key: 'personNo',
            width: 140,
            align: 'center',
            render: (text: string) => {
                // 주민번호 마스킹 처리 (앞 6자리 + 뒤 1자리 + *******)
                if (!text) return '-';
                if (text.length >= 7) {
                    return `${text.substring(0, 6)}-${text.substring(6, 7)}******`;
                }
                return text;
            },
        },
        {
            title: '전화번호',
            dataIndex: 'mobileNo',
            key: 'mobileNo',
            width: 140,
            align: 'center',
            render: (text) => text || '-',
        },
        {
            title: '그룹',
            dataIndex: 'personGrpNm',
            key: 'personGrpNm',
            width: 120,
            align: 'center',
            render: (text, record) => text || record.personGrp || '-',
        },
        {
            title: '상태',
            dataIndex: 'useYn',
            key: 'useYn',
            width: 100,
            align: 'center',
            render: (useYn: string) => (
                <div className="status-badge">
                    <span className={`status-dot ${useYn === 'Y' ? 'active' : 'inactive'}`} />
                    {useYn === 'Y' ? '활성' : '비활성'}
                </div>
            ),
        },
        {
            title: '최근점수',
            dataIndex: 'recentScore',
            key: 'recentScore',
            width: 100,
            align: 'center',
            render: (score) => <Text strong>{score}</Text>,
        },
        {
            title: '상세',
            key: 'action',
            width: 80,
            align: 'center',
            render: () => <Button type="text" size="small">: </Button>, // 디자인상 아이콘이 흐릿하게 보임, 텍스트나 아이콘으로 대체
        },
    ];

    return (
        <div className="credit-evaluation-target-page">
            {/* 헤더 */}
            <div className="page-header">
                <Title level={4} style={{ margin: 0 }}>신용평가 대상자 목록</Title>
                <Button type="primary" icon={<SearchOutlined />} style={{ visibility: 'hidden' }}>
                    {/* 우측 상단 버튼 공간 확보용 (필요 시 추가) */}
                    + 신규등록
                </Button>
            </div>

            {/* 조회 조건 */}
            <Card className="search-card" size="small">
                <div className="search-title">■ 조회조건</div>
                <Form form={form} layout="inline" className="search-form">
                    <Form.Item name="personNm">
                        <Input placeholder="검색어 입력" style={{ width: 200 }} />
                    </Form.Item>
                    <Form.Item name="personGrp">
                        {/* 그룹 선택은 현재 데이터 연동 없이 하드코딩 혹은 API 연동 필요. 일단 디자인 따름 */}
                        <Select placeholder="그룹 전체" style={{ width: 150 }} allowClear>
                            <Option value="VIP">VIP</Option>
                            <Option value="NORMAL">일반</Option>
                        </Select>
                    </Form.Item>
                    {/* 이미지에는 그룹 전체가 두 개처럼 보임(오타일수도, 대분류/중분류일수도). 하나만 구현 */}
                    <Form.Item name="useYn">
                        <Select placeholder="상태 전체" style={{ width: 150 }} allowClear>
                            <Option value="Y">활성</Option>
                            <Option value="N">비활성</Option>
                        </Select>
                    </Form.Item>

                    {/* 우측 정렬된 버튼들 */}
                    <div style={{ marginLeft: 'auto', display: 'flex', gap: '8px' }}>
                        <Button type="primary" onClick={handleSearch} icon={<SearchOutlined />}>
                            검색
                        </Button>
                        <Button onClick={handleReset} icon={<ReloadOutlined />}>
                            초기화
                        </Button>
                        <Button icon={<FileExcelOutlined />}>
                            엑셀
                        </Button>
                    </div>
                </Form>
            </Card>

            {/* 결과 목록 */}
            <Card className="table-card" size="small">
                <div className="table-title">■ 조회결과 (총 {total}건)</div>

                <Table
                    rowSelection={rowSelection}
                    columns={columns}
                    dataSource={dataSource}
                    rowKey="personId"
                    loading={loading}
                    pagination={{
                        current: page,
                        pageSize: pageSize,
                        total: total,
                        showSizeChanger: true,
                        onChange: (p, s) => {
                            setPage(p);
                            setPageSize(s);
                            fetchData(p);
                        },
                    }}
                    size="middle"
                    bordered
                />

                {/* 하단 액션 버튼 (페이지네이션 아래에 배치될 수도 있고, 커스텀 필요) */}
                <div className="footer-actions" style={{ marginTop: '16px' }}>
                    <Text type="secondary">선택: {selectedRowKeys.length}건</Text>
                    <Popconfirm
                        title="일괄 삭제"
                        description="선택한 항목을 정말 삭제하시겠습니까?"
                        onConfirm={handleBatchDelete}
                        okText="예"
                        cancelText="아니오"
                        disabled={selectedRowKeys.length === 0}
                    >
                        <Button danger type="primary" disabled={selectedRowKeys.length === 0}>
                            일괄 삭제
                        </Button>
                    </Popconfirm>
                </div>
            </Card>
        </div>
    );
};

export default CreditEvaluationTargetPage;
