import { Card, Row, Col, Form, Button } from 'react-bootstrap';
import './account-fields-card.css';
import { useEffect, useState } from 'react';
import { useController, useFormContext } from 'react-hook-form';
import type { UserDTO } from '../../dto/user-dto';
import { API_BASE_URL } from '../../service/api-config';

export interface AccountFieldsCard {
    loggedUser?: UserDTO;
}

const base_url = API_BASE_URL;

export default function AccountFieldsCard({ loggedUser }: AccountFieldsCard) {
    const [, setImage] = useState<File | null>(null);
    const [imagePreviewUrl, setImagePreviewUrl] = useState<string | null>(null);
    const [imageError, setImageError] = useState<boolean>(false);

    const { control, register } = useFormContext();
    const emailField = useController({ name: "email", control });
    const phoneField = useController({ name: "phone", control });
    const userNameField = useController({ name: "userName", control });
    const imageField = register("image");

    function handlePreview(event: React.ChangeEvent<HTMLInputElement>) {
        const file = event.target.files?.[0];

        if (!file) {
            setImage(null);
            setImagePreviewUrl(null);
            return;
        }

        setImage(file);
        setImagePreviewUrl(URL.createObjectURL(file));
    }

    useEffect(() => {
        return () => {
            if (imagePreviewUrl)
                URL.revokeObjectURL(imagePreviewUrl);
        }
    }, [imagePreviewUrl]);

    useEffect(() => {
        setImageError(false);
    }, [loggedUser?.id]);

    const imageUrl = imagePreviewUrl ?? (loggedUser && !imageError ? `${base_url}/user/${loggedUser.id}/image` : null);

    return (
        <Card className="ot-account-fields">
            <Row className="g-4">
                <Col md={4} className="ot-account-fields__avatar-col">
                    <div className="ot-account-fields__avatar">
                        {imageUrl ? (
                            <img src={imageUrl} alt="Foto de perfil" onError={() => setImageError(true)} />
                        ) : (
                            <svg width="55%" height="55%" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
                                <circle cx="12" cy="9" r="3.5" />
                                <path d="M5 20c0-3.5 3.1-6 7-6s7 2.5 7 6" />
                            </svg>
                        )}
                    </div>
                    <Button variant="outline-dark" className="ot-account-fields__upload-btn" as="label" htmlFor="upload-image">
                        Subir archivo
                    </Button>
                    <input
                        {...imageField}
                        type="file"
                        className="d-none"
                        id="upload-image"
                        accept=".png, .jpg, .webp"
                        onChange={(event) => {
                            imageField.onChange(event);
                            handlePreview(event);
                        }}
                    />
                </Col>

                <Col md={8}>
                    <Row className="g-3">
                        <Col sm={6}>
                            <Form.Group controlId="email">
                                <Form.Label>Correo electrónico</Form.Label>
                                <Form.Control
                                    {...emailField.field}
                                    isInvalid={emailField.fieldState.isDirty && emailField.fieldState.invalid}
                                    isValid={emailField.fieldState.isDirty && !emailField.fieldState.invalid}
                                    type="email" />
                                <Form.Control.Feedback type="invalid">
                                    {emailField.fieldState.error?.message as string}
                                </Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col sm={6}>
                            <Form.Group controlId="phone">
                                <Form.Label>Número de teléfono</Form.Label>
                                <Form.Control
                                    type="tel"
                                    {...phoneField.field}
                                    isInvalid={phoneField.fieldState.isDirty && phoneField.fieldState.invalid}
                                    isValid={phoneField.fieldState.isDirty && !phoneField.fieldState.invalid}
                                />
                                <Form.Control.Feedback type="invalid">
                                    {phoneField.fieldState.error?.message as string}
                                </Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col xs={12}>
                            <Form.Group controlId="username">
                                <Form.Label>Nombre de usuario</Form.Label>
                                <Form.Control
                                    type="text"
                                    {...userNameField.field}
                                    isInvalid={userNameField.fieldState.isDirty && userNameField.fieldState.invalid}
                                    isValid={userNameField.fieldState.isDirty && !userNameField.fieldState.invalid}
                                />
                                <Form.Control.Feedback type="invalid">
                                    {userNameField.fieldState.error?.message as string}
                                </Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>
                </Col>
            </Row>
        </Card>
    );
}