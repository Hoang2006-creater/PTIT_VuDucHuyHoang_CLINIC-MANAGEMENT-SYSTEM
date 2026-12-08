import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { UserPlus } from 'lucide-react';
import { authService } from '../../services/authService';
import { useToastStore } from '../../store/toastStore';
import { extractApiError } from '../../utils/errorUtils';
import { ROUTES } from '../../constants/routes';
import { Input } from '../../components/ui/Input';
import { Button } from '../../components/ui/Button';
import { ErrorMessage } from '../../components/ui/ErrorMessage';

export function RegisterPage() {
  const navigate = useNavigate();
  const addToast = useToastStore((state) => state.addToast);
  const [serverError, setServerError] = useState('');

  const {
    register,
    handleSubmit,
    watch,
    setError,
    formState: { errors, isSubmitting },
  } = useForm({
    defaultValues: {
      fullName: '',
      email: '',
      phoneNumber: '',
      password: '',
      confirmPassword: '',
    },
  });

  const passwordValue = watch('password');

  const onSubmit = async (values) => {
    setServerError('');
    try {
      await authService.register({
        fullName: values.fullName.trim(),
        email: values.email.trim(),
        phoneNumber: values.phoneNumber.trim() || undefined,
        password: values.password,
      });

      addToast({
        type: 'success',
        title: 'Đăng ký thành công',
        message: 'Tài khoản bệnh nhân đã được tạo. Vui lòng đăng nhập.',
      });
      navigate(ROUTES.LOGIN);
    } catch (error) {
      const apiError = extractApiError(error);
      setServerError(apiError.message);
      Object.entries(apiError.errors || {}).forEach(([field, msg]) => {
        if (['fullName', 'email', 'phoneNumber', 'password'].includes(field)) {
          setError(field, { type: 'server', message: String(msg) });
        }
      });
    }
  };

  return (
    <div className="flex min-h-[calc(100vh-8rem)] items-center justify-center px-4 py-12">
      <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
        <div className="mb-6 text-center">
          <div className="mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-xl bg-secondary-50 text-secondary">
            <UserPlus className="h-6 w-6" aria-hidden="true" />
          </div>
          <h1 className="text-2xl font-bold text-ink">Đăng ký tài khoản bệnh nhân</h1>
          <p className="mt-1 text-sm text-slate-600">
            Tài khoản đăng ký công khai được cấp mặc định vai trò Bệnh nhân
          </p>
        </div>

        {serverError && (
          <div className="mb-5">
            <ErrorMessage title="Không thể đăng ký" message={serverError} />
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
          <Input
            label="Họ và tên"
            type="text"
            autoComplete="name"
            placeholder="Nguyễn Văn An"
            required
            error={errors.fullName?.message}
            {...register('fullName', {
              required: 'Vui lòng nhập họ và tên',
              minLength: { value: 2, message: 'Họ và tên cần tối thiểu 2 ký tự' },
              maxLength: { value: 150, message: 'Họ và tên không vượt quá 150 ký tự' },
            })}
          />

          <Input
            label="Email"
            type="email"
            autoComplete="email"
            placeholder="name@example.com"
            required
            error={errors.email?.message}
            {...register('email', {
              required: 'Vui lòng nhập email',
              pattern: {
                value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
                message: 'Định dạng email không hợp lệ',
              },
            })}
          />

          <Input
            label="Số điện thoại"
            type="tel"
            autoComplete="tel"
            placeholder="0901234567"
            helperText="Không bắt buộc trong giai đoạn tạo tài khoản cơ bản"
            error={errors.phoneNumber?.message}
            {...register('phoneNumber', {
              pattern: {
                value: /^$|^[0-9+\-()\s]{8,20}$/,
                message: 'Số điện thoại không hợp lệ',
              },
            })}
          />

          <Input
            label="Mật khẩu"
            type="password"
            autoComplete="new-password"
            placeholder="Tối thiểu 8 ký tự, gồm chữ hoa, chữ thường và số"
            required
            error={errors.password?.message}
            {...register('password', {
              required: 'Vui lòng nhập mật khẩu',
              minLength: { value: 8, message: 'Mật khẩu phải có ít nhất 8 ký tự' },
              pattern: {
                value: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/,
                message: 'Mật khẩu cần có ít nhất 1 chữ hoa, 1 chữ thường và 1 chữ số',
              },
            })}
          />

          <Input
            label="Xác nhận mật khẩu"
            type="password"
            autoComplete="new-password"
            placeholder="Nhập lại mật khẩu"
            required
            error={errors.confirmPassword?.message}
            {...register('confirmPassword', {
              required: 'Vui lòng xác nhận mật khẩu',
              validate: (value) => value === passwordValue || 'Mật khẩu xác nhận không khớp',
            })}
          />

          <Button type="submit" isLoading={isSubmitting} className="w-full" size="lg">
            <UserPlus className="h-4 w-4" aria-hidden="true" />
            Tạo tài khoản
          </Button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-600">
          Đã có tài khoản?{' '}
          <Link to={ROUTES.LOGIN} className="font-semibold text-primary hover:underline">
            Đăng nhập
          </Link>
        </p>
      </div>
    </div>
  );
}
