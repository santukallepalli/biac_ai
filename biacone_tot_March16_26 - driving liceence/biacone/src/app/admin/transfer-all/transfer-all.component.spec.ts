import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { TransferAllComponent } from './transfer-all.component';

describe('TransferAllComponent', () => {
  let component: TransferAllComponent;
  let fixture: ComponentFixture<TransferAllComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ TransferAllComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TransferAllComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
