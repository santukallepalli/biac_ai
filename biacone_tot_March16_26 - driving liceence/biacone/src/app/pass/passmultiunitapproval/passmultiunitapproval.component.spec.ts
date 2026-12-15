import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassmultiunitapprovalComponent } from './passmultiunitapproval.component';

describe('PassmultiunitapprovalComponent', () => {
  let component: PassmultiunitapprovalComponent;
  let fixture: ComponentFixture<PassmultiunitapprovalComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassmultiunitapprovalComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassmultiunitapprovalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
