import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { SecurityApprovalComponent } from './security-approval.component';

describe('SecurityApprovalComponent', () => {
  let component: SecurityApprovalComponent;
  let fixture: ComponentFixture<SecurityApprovalComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ SecurityApprovalComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SecurityApprovalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
